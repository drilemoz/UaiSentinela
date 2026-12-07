package alsistemas.uaisentinela.launcher

import android.os.SystemClock
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.net.HttpURLConnection
import java.security.MessageDigest

internal data class LauncherRelease(
    val version: LauncherUpdatePolicy.Version, val tag: String, val notes: String,
    val asset: LauncherAsset?
)
internal data class LauncherAsset(val name: String, val url: String, val size: Long, val sha256: String)

internal object LauncherUpdateClient {
    private val policy = LauncherUpdatePolicy
    private fun connection(url: URI): HttpURLConnection = (url.toURL().openConnection() as HttpURLConnection).apply {
        connectTimeout = 10_000
        readTimeout = 15_000
        instanceFollowRedirects = false
        setRequestProperty("User-Agent", "UaiSentinela/Android")
        setRequestProperty("Accept-Encoding", "identity")
    }
    private val sharedQuery = SharedReleaseQuery(SystemClock::elapsedRealtime, ::fetchReleaseBody)

    fun releases(force: Boolean = false): String = sharedQuery.query(force, SystemClock.elapsedRealtime())

    fun check(installed: LauncherUpdatePolicy.Version, abis: List<String>): LauncherRelease? =
        select(JSONArray(releases()), installed, abis)

    private fun fetchReleaseBody(): String {
        val c = connection(URI("https://api.github.com/repos/${policy.repository}/releases?per_page=20"))
        try {
            c.setRequestProperty("Accept", "application/vnd.github+json")
            if (c.responseCode != 200) error("GitHub respondeu HTTP ${c.responseCode}")
            val body = ByteArrayOutputStream()
            c.inputStream.use { input ->
                val buffer = ByteArray(8192)
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    if (body.size() + n > policy.maxResponseBytes) error("Resposta muito grande")
                    body.write(buffer, 0, n)
                }
            }
            return body.toString("UTF-8")
        } finally { c.disconnect() }
    }
    internal fun select(entries: JSONArray, installed: LauncherUpdatePolicy.Version, abis: List<String>): LauncherRelease? {
        var chosen: LauncherRelease? = null
        for (i in 0 until minOf(entries.length(), 40)) {
            val entry = entries.optJSONObject(i) ?: continue
            if (entry.optBoolean("draft")) continue
            val tag = entry.optString("tag_name")
            val version = policy.version(tag) ?: continue
            if (!version.newerThan(installed) || version.build <= (chosen?.version?.build ?: 0)) continue
            val assets = entry.optJSONArray("assets") ?: JSONArray()
            var asset: LauncherAsset? = null
            for (abi in policy.preferredAbis(abis)) {
                val name = policy.assetName(version, abi)
                for (j in 0 until assets.length()) {
                    val a = assets.optJSONObject(j) ?: continue
                    if (a.optString("name") != name || a.optString("state") != "uploaded") continue
                    val url = a.optString("browser_download_url")
                    val size = (a.opt("size") as? Number)?.toLong() ?: continue
                    val hash = policy.digest(a.optString("digest")) ?: continue
                    if (size !in 1L..policy.maxApkBytes || !policy.validAssetUrl(url, tag, name)) continue
                    asset = LauncherAsset(name, url, size, hash)
                    break
                }
                if (asset != null) break
            }
            chosen = LauncherRelease(version, tag, entry.optString("body").take(1800), asset)
        }
        return chosen
    }
    fun download(release: LauncherRelease, cache: File, cancelled: () -> Boolean, progress: (Long) -> Unit) {
        val asset = release.asset ?: error("Sem APK verificável")
        check(policy.validAssetUrl(asset.url, release.tag, asset.name))
        check(asset.size in 1L..policy.maxApkBytes)
        val dir = File(cache, "UaiSentinela").apply { mkdirs() }
        val pending = File.createTempFile("launcher-pending-", ".apk", dir)
        val verified = File(dir, "launcher-update-${release.version.build}-${asset.sha256}.apk")
        var c: HttpURLConnection? = null
        try {
            var uri = URI(asset.url)
            for (i in 0..5) {
                if (cancelled()) error("Download cancelado")
                check(policy.validRedirect(uri)) { "Redirecionamento não autorizado" }
                val next = connection(uri)
                c = next
                val status = next.responseCode
                if (status in listOf(301, 302, 303, 307, 308)) {
                    val location = next.getHeaderField("Location") ?: error("Redirecionamento inválido")
                    uri = uri.resolve(location)
                    next.disconnect(); c = null
                    continue
                }
                if (status != 200) error("Download HTTP $status")
                break
            }
            val response = c ?: error("Limite de redirecionamentos")
            if (response.contentLengthLong >= 0 && response.contentLengthLong != asset.size) error("Tamanho publicado não confere")
            val digest = MessageDigest.getInstance("SHA-256")
            var count = 0L
            response.inputStream.use { input -> pending.outputStream().buffered().use { output ->
                val buffer = ByteArray(32768)
                while (true) {
                    if (cancelled()) error("Download cancelado")
                    val n = input.read(buffer)
                    if (n < 0) break
                    count += n
                    if (count > asset.size) error("APK excede tamanho publicado")
                    output.write(buffer, 0, n); digest.update(buffer, 0, n); progress(count)
                }
            } }
            val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
            if (cancelled()) error("Download cancelado")
            if (count != asset.size || actual != asset.sha256) error("Tamanho ou SHA-256 não confere")
            // Atomic replacement; no partial file is offered to the installer.
            java.nio.file.Files.move(pending.toPath(), verified.toPath(),
                java.nio.file.StandardCopyOption.ATOMIC_MOVE, java.nio.file.StandardCopyOption.REPLACE_EXISTING)
        } finally { c?.disconnect(); pending.delete() }
    }
}
