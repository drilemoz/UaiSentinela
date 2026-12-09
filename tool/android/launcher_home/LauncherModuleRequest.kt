package alsistemas.uaisentinela.launcher

/** Stable allowlisted destinations. Opening a screen never grants permissions or starts a service here. */
internal enum class LauncherModule(
    val id: String, val label: String, val description: String,
    val symbol: String, val group: ModuleGroup
) {
    MAPS("maps", "Mapas", "Mapas e navegação", "⌖", ModuleGroup.TRAVEL),
    TRIPS("trips", "Planejamento de viagem", "Rotas, etapas e planejamento", "↗", ModuleGroup.TRAVEL),
    CAMERAS("cameras", "Câmeras", "Cadastro e seleção de câmeras", "▣", ModuleGroup.MONITOR),
    HISTORY("history", "Histórico", "Eventos registrados", "◷", ModuleGroup.MONITOR),
    DEVICE("device", "Meu celular", "Bateria, recursos e informações do aparelho", "▤", ModuleGroup.DEVICE),
    SETTINGS("settings", "Ajustes do Sentinela", "Configurações gerais do aplicativo", "⚙", ModuleGroup.SYSTEM),
    HEALTH("health", "Saúde do sistema", "Estado dos serviços e recursos", "♥", ModuleGroup.DEVICE),
    APPEARANCE("appearance", "Tema e cores do Sentinela", "Aparência compartilhada", "◉", ModuleGroup.SYSTEM),
    BACKUP("backup", "Armazenamento e backup geral", "Exportar e restaurar dados", "▥", ModuleGroup.SYSTEM),
    DIAGNOSTICS("diagnostics", "Diagnóstico geral", "Erros e relatórios", "!", ModuleGroup.SYSTEM),
    UPDATES("updates", "Atualizações do Sentinela", "Consultar e gerenciar atualizações", "↻", ModuleGroup.SYSTEM),
    MONITOR("monitor", "Monitoramento", "Conectar a uma câmera remota e configurar análise", "◎", ModuleGroup.MONITOR),
    CLOCK("clock", "Relógio", "Horário, clima, bateria e sincronização", "◷", ModuleGroup.DEVICE),
    GALLERY("gallery", "Galeria", "Mídias locais e de câmeras cadastradas", "▧", ModuleGroup.MONITOR),
    STATISTICS("statistics", "Estatísticas", "Resumo dos eventos por período", "▥", ModuleGroup.MONITOR)
}

internal enum class ModuleGroup(val label: String) {
    DEVICE("Celular e energia"), TRAVEL("Mapas e viagens"),
    MONITOR("Câmeras e monitoramento"), SYSTEM("Sistema e integração")
}

/** Native destinations do not enter the Flutter mailbox. IDs are reserved for future shortcuts. */
internal enum class NativeModule(val id: String, val label: String, val description: String,
                                 val symbol: String, val group: ModuleGroup) {
    ENERGY("energy", "Energia rápida (HOME)", "Painel nativo de bateria", "ϟ", ModuleGroup.DEVICE),
    AL_SYSTEMS("al_systems", "AL Sistemas", "Central de sincronização existente", "⇄", ModuleGroup.SYSTEM)
}

/** Metadata and typed dispatch only; no services, permissions, polling or Android dependencies. */
internal sealed class ModuleEntry {
    abstract val id: String
    abstract val label: String
    abstract val description: String
    abstract val symbol: String
    abstract val group: ModuleGroup

    data class Flutter(val module: LauncherModule) : ModuleEntry() {
        override val id get() = module.id
        override val label get() = module.label
        override val description get() = module.description
        override val symbol get() = module.symbol
        override val group get() = module.group
    }
    data class Native(val module: NativeModule) : ModuleEntry() {
        override val id get() = module.id
        override val label get() = module.label
        override val description get() = module.description
        override val symbol get() = module.symbol
        override val group get() = module.group
    }
}

internal object LauncherModuleCatalog {
    val entries: List<ModuleEntry> = NativeModule.values().map { ModuleEntry.Native(it) } +
        LauncherModule.values().map { ModuleEntry.Flutter(it) }
    fun find(id: String): ModuleEntry? = entries.firstOrNull { it.id == id }
    fun inGroup(group: ModuleGroup): List<ModuleEntry> = entries.filter { it.group == group }

    fun shortcutClass(packageName: String, entry: ModuleEntry): String = "$packageName.internal_module.${entry.id}"

    fun resolveShortcut(packageName: String, componentPackage: String, className: String): ModuleEntry? {
        if (componentPackage != packageName) return null
        val prefix = "$packageName.internal_module."
        if (!className.startsWith(prefix)) return null
        return find(className.removePrefix(prefix))
    }
}

/** Process-local mailbox. Only the matching receipt can remove a request.
 * No route strings are accepted from exported Activity intents. */
internal object LauncherModuleRequest {
    const val CHANNEL = "uaisentinela/launcher_modules"
    private const val TTL_MS = 120_000L
    private data class Request(val module: LauncherModule, val created: Long, val token: String, val origin: String)
    private var pending: Request? = null
    private var sequence = 0L

    @Synchronized fun nextTraceId(): String = (++sequence).toString()

    @Synchronized fun offer(module: LauncherModule, now: Long, origin: String = "home"): String {
        val token = nextTraceId()
        pending = Request(module, now, token, origin)
        return token
    }

    @Synchronized fun cancel(token: String): Boolean {
        if (pending?.token != token) return false
        pending = null
        return true
    }

    /** A rejected policy request is terminal, but is never recorded as a successful navigation. */
    fun validOutcome(value: String?) = value in setOf("pushed", "current", "covered", "blocked", "invalid")

    private fun valid(now: Long): Request? {
        val request = pending ?: return null
        if (now < request.created || now - request.created > TTL_MS) {
            pending = null
            return null
        }
        return request
    }

    @Synchronized fun peek(now: Long): Map<String, String>? = valid(now)?.let {
        mapOf("id" to it.module.id, "token" to it.token, "origin" to it.origin)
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
