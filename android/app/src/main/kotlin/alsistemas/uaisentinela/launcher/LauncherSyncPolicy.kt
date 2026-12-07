package alsistemas.uaisentinela.launcher

import java.util.UUID
import java.net.URI
import java.util.Locale

/** Local preparation only. This descriptor is not a negotiated server protocol. */
internal object LauncherSyncPolicy {
    const val DEFAULT_ORIGIN = "https://painel.iguatama.online"
    val intervals = listOf(15, 30, 60, 120, 240, 480, 1440)
    const val SCHEMA = 1
    const val APP_ID = "alsistemas.uaisentinela"

    enum class Network(val label: String) {
        UNKNOWN("Estado da rede indisponível"), OFFLINE("Sem rede ativa"),
        UNVALIDATED("Rede ativa, internet não validada"), VALIDATED("Internet validada pelo Android")
    }

    fun network(known: Boolean, connected: Boolean, validated: Boolean): Network = when {
        !known -> Network.UNKNOWN
        !connected -> Network.OFFLINE
        validated -> Network.VALIDATED
        else -> Network.UNVALIDATED
    }

    fun validId(value: String): Boolean = runCatching {
        val uuid = UUID.fromString(value)
        uuid.toString() == value && uuid.version() == 4 && uuid.variant() == 2
    }.getOrDefault(false)

    fun newId(): String = UUID.randomUUID().toString()

    /** Only an explicit HTTPS origin, never credentials, paths or query tokens. */
    fun serverOrigin(value: String): String? = runCatching {
        val candidate = value.trim()
        require(candidate.length <= 512)
        val uri = URI(candidate)
        val host = requireNotNull(uri.host)
        require(uri.scheme.equals("https", ignoreCase = true) && uri.rawUserInfo == null)
        require(uri.rawQuery == null && uri.rawFragment == null)
        require(uri.rawPath.isNullOrEmpty() || uri.rawPath == "/")
        require(uri.port == -1 || uri.port in 1..65535)
        // Reject malformed/empty ports and any authority other than host[:port].
        val authority = host + if (uri.port == -1) "" else ":${uri.port}"
        require(uri.rawAuthority.equals(authority, ignoreCase = true))
        URI("https", null, host.lowercase(Locale.ROOT),
            if (uri.port == 443) -1 else uri.port, null, null, null).toASCIIString()
    }.getOrNull()

    data class Descriptor(val installationId: String, val versionName: String, val versionCode: Long) {
        init {
            require(validId(installationId))
            require(versionName.isNotBlank() && versionCode > 0)
        }
        val schema: Int get() = SCHEMA
        val appId: String get() = APP_ID
    }
}
