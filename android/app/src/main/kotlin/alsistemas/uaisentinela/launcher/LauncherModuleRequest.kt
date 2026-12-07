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

/** Process-local, one-shot mailbox. Never accepts route strings from exported Activity intents. */
internal object LauncherModuleRequest {
    const val CHANNEL = "uaisentinela/launcher_modules"
    private const val TTL_MS = 120_000L
    private var pending: Pair<LauncherModule, Long>? = null

    @Synchronized fun offer(module: LauncherModule, now: Long) {
        pending = module to now
    }

    @Synchronized fun take(now: Long): String? {
        val request = pending ?: return null
        pending = null
        return request.first.id.takeIf { now >= request.second && now - request.second <= TTL_MS }
    }

    @Synchronized fun clear() { pending = null }
}
