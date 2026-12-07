package alsistemas.uaisentinela.launcher

/** Stable allowlisted destinations. Opening a screen never grants permissions or starts a service here. */
internal enum class LauncherModule(val id: String, val label: String) {
    MAPS("maps", "Mapas"), TRIPS("trips", "Planejamento de viagem"),
    CAMERAS("cameras", "Câmeras"), HISTORY("history", "Histórico"),
    DEVICE("device", "Meu celular"), SETTINGS("settings", "Ajustes do Sentinela"),
    HEALTH("health", "Saúde do sistema"),
    APPEARANCE("appearance", "Tema e cores do Sentinela"),
    BACKUP("backup", "Armazenamento e backup geral"),
    DIAGNOSTICS("diagnostics", "Diagnóstico geral"),
    UPDATES("updates", "Atualizações do Sentinela")
}

/** Process-local mailbox. Only the matching receipt can remove a request.
 * No route strings are accepted from exported Activity intents. */
internal object LauncherModuleRequest {
    const val CHANNEL = "uaisentinela/launcher_modules"
    private const val TTL_MS = 120_000L
    private data class Request(val module: LauncherModule, val created: Long, val token: String)
    private var pending: Request? = null
    private var sequence = 0L

    @Synchronized fun offer(module: LauncherModule, now: Long) {
        pending = Request(module, now, (++sequence).toString())
    }

    private fun valid(now: Long): Request? {
        val request = pending ?: return null
        if (now < request.created || now - request.created > TTL_MS) {
            pending = null
            return null
        }
        return request
    }

    @Synchronized fun peek(now: Long): Map<String, String>? = valid(now)?.let {
        mapOf("id" to it.module.id, "token" to it.token)
    }

    @Synchronized fun acknowledge(token: String, now: Long): Boolean {
        val request = valid(now) ?: return false
        if (request.token != token) return false
        pending = null
        return true
    }

    // Legacy destructive read kept for compatibility with existing policy tests.
    @Synchronized fun take(now: Long): String? {
        val request = valid(now) ?: return null
        pending = null
        return request.module.id
    }

    @Synchronized fun clear() { pending = null }
}
