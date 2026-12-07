package alsistemas.uaisentinela.launcher

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.security.KeyStore
import java.time.Instant
import java.util.concurrent.atomic.AtomicBoolean
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.net.ssl.HttpsURLConnection

/** Explicit, foreground actions only. No reports, remote commands or background polling. */
internal object LauncherSyncClient {
    const val SERVER_APP_ID = "uai-sentinela"
    private const val KEY_ALIAS = "uai-al-sync-v1"
    private val credentialPattern = Regex("[a-f0-9]{32}\\.[a-f0-9]{64}")
    private val busy = AtomicBoolean(false)
    fun begin() = busy.compareAndSet(false, true)
    fun end() { busy.set(false) }
    fun validCode(code: String) = credentialPattern.matches(code)
    data class Link(val origin: String, val deviceId: String, val token: String, val expiresAt: String) {
        override fun toString() = "Link(redacted)"
    }
    class HttpFailure(val status: Int): Exception("HTTP $status")
    private fun file(context: Context) = AtomicFile(File(context.noBackupFilesDir, "al-sync-credential-v1"))
    private fun key(create: Boolean): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        check(create) { "Credencial local indisponível" }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build())
            generateKey()
        }
    }
    private fun parse(origin: String, data: JSONObject): Link {
        require(data.getString("appId") == SERVER_APP_ID)
        val id = data.getString("deviceId")
        val token = data.getString("token")
        val expires = data.getString("expiresAt")
        require(validCode(token) && token.substringBefore('.') == id)
        Instant.parse(expires)
        return Link(origin, id, token, expires)
    }
    fun read(context: Context): Link? {
        val f = file(context)
        if (!f.baseFile.exists() && !File(f.baseFile.path + ".bak").exists()) return null
        val bytes = f.readFully()
        require(bytes.size in 29..4096)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(false), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
        val obj = JSONObject(String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8))
        val origin = obj.getString("origin")
        require(LauncherSyncPolicy.serverOrigin(origin) == origin)
        return parse(origin, obj)
    }
    private fun save(context: Context, link: Link) {
        val obj = JSONObject().put("origin", link.origin).put("appId", SERVER_APP_ID)
            .put("deviceId", link.deviceId).put("token", link.token).put("expiresAt", link.expiresAt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(true))
        require(cipher.iv.size == 12)
        val bytes = cipher.iv + cipher.doFinal(obj.toString().toByteArray(Charsets.UTF_8))
        val f = file(context)
        val stream = f.startWrite()
        try { stream.write(bytes); f.finishWrite(stream) }
        catch (e: Exception) { f.failWrite(stream); throw e }
        check(read(context) == link)
    }
    fun forget(context: Context) { file(context).delete(); check(read(context) == null) }
    private fun post(origin: String, route: String, payload: JSONObject, token: String? = null): JSONObject {
        require(LauncherSyncPolicy.serverOrigin(origin) == origin)
        require(route == "pair" || route == "capabilities")
        val connection = URI("$origin/api/sync/v1/$route").toURL().openConnection() as HttpsURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.useCaches = false
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            connection.setRequestProperty("Accept", "application/json")
            if (token != null) connection.setRequestProperty("Authorization", "Bearer $token")
            val bytes = payload.toString().toByteArray(Charsets.UTF_8)
            require(bytes.size <= 2048)
            connection.setFixedLengthStreamingMode(bytes.size)
            connection.outputStream.use { it.write(bytes) }
            val status = connection.responseCode
            if (status != 200) throw HttpFailure(status)
            val output = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(2048)
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    require(output.size() + n <= 16384)
                    output.write(buffer, 0, n)
                }
            }
            return JSONObject(output.toString("UTF-8"))
        } finally { connection.disconnect() }
    }
    fun pair(context: Context, origin: String, code: String): Link {
        require(validCode(code))
        check(read(context) == null)
        val result = post(origin, "pair", JSONObject().put("appId", SERVER_APP_ID).put("code", code).put("consent", true))
        val link = parse(origin, result)
        require(link.deviceId == code.substringBefore('.'))
        save(context, link)
        return link
    }
    fun capabilities(context: Context, origin: String): Int {
        val link = checkNotNull(read(context))
        require(link.origin == origin)
        val result = post(origin, "capabilities", JSONObject().put("consent", true), link.token)
        require(result.getString("appId") == SERVER_APP_ID && result.getInt("protocol") == 1)
        val operations = result.getJSONArray("operations")
        require((0 until operations.length()).any { operations.optString(it) == "report" })
        return result.getJSONArray("reportExtensions").length()
    }
}
