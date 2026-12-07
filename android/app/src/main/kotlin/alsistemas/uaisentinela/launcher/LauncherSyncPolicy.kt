package alsistemas.uaisentinela.launcher

import java.util.UUID

/** Local preparation only. This descriptor is not a negotiated server protocol. */
internal object LauncherSyncPolicy {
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

    data class Descriptor(val installationId: String, val versionName: String, val versionCode: Long) {
        init {
            require(validId(installationId))
            require(versionName.isNotBlank() && versionCode > 0)
        }
        val schema: Int get() = SCHEMA
        val appId: String get() = APP_ID
    }
}
