package alsistemas.uaisentinela.launcher

import android.os.SystemClock
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import java.net.URI
import java.net.HttpURLConnection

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
        val c = connection(URI("https://api.github.com/repos/${policy.repository}/releases?per_page=40"))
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
            if (entry.optBoolean("draft") || entry.optBoolean("prerelease")) continue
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
            chosen = LauncherRelease(version, tag, (entry.opt("body") as? String).orEmpty().take(16000), asset)
        }
        return chosen
    }
}
