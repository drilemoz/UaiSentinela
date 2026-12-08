package alsistemas.uaisentinela.launcher

/** Stable persisted IDs, independent of translated labels and Android APIs. */
internal enum class HomeWidget(val id: String, val label: String) {
    NONE("none", "Nenhum"), DEVICE("device", "Memória e armazenamento"), UPTIME("uptime", "Tempo ligado"), ENERGY("energy", "Energia e autonomia"),
    MAPS("maps", "Mapas e localização"),
    TRIPS(LauncherModule.TRIPS.id, LauncherModule.TRIPS.label),
    CAMERAS(LauncherModule.CAMERAS.id, LauncherModule.CAMERAS.label),
    MONITOR(LauncherModule.MONITOR.id, LauncherModule.MONITOR.label),
    HISTORY(LauncherModule.HISTORY.id, LauncherModule.HISTORY.label),
    GALLERY(LauncherModule.GALLERY.id, LauncherModule.GALLERY.label),
    STATISTICS(LauncherModule.STATISTICS.id, LauncherModule.STATISTICS.label),
    AL_SYSTEMS(NativeModule.AL_SYSTEMS.id, NativeModule.AL_SYSTEMS.label)
}

internal enum class HomeShortcut(val id: String, val label: String, val module: LauncherModule? = null) {
    ENERGY(NativeModule.ENERGY.id, "Energia"), UPDATES(LauncherModule.UPDATES.id, "Atualizações"),
    INTERNET("internet", "Internet"), BLUETOOTH("bluetooth", "Bluetooth"),
    DISPLAY("display", "Tela"), SOUND("sound", "Som"), STORAGE("storage", "Armazenamento"),
    MAPS("module_maps", LauncherModule.MAPS.label, LauncherModule.MAPS),
    TRIPS("module_trips", LauncherModule.TRIPS.label, LauncherModule.TRIPS),
    CAMERAS("module_cameras", LauncherModule.CAMERAS.label, LauncherModule.CAMERAS),
    HISTORY("module_history", LauncherModule.HISTORY.label, LauncherModule.HISTORY),
    DEVICE("module_device", LauncherModule.DEVICE.label, LauncherModule.DEVICE),
    APP_SETTINGS("module_settings", LauncherModule.SETTINGS.label, LauncherModule.SETTINGS),
    HEALTH("module_health", LauncherModule.HEALTH.label, LauncherModule.HEALTH),
    AL_SYSTEMS(NativeModule.AL_SYSTEMS.id, NativeModule.AL_SYSTEMS.label),
    MONITOR("module_monitor", LauncherModule.MONITOR.label, LauncherModule.MONITOR),
    GALLERY("module_gallery", LauncherModule.GALLERY.label, LauncherModule.GALLERY),
    STATISTICS("module_statistics", LauncherModule.STATISTICS.label, LauncherModule.STATISTICS)
}

internal data class LauncherWidgetConfig(
    val widget: HomeWidget = HomeWidget.NONE,
    val shortcuts: List<HomeShortcut> = emptyList()
) {
    val visible: Boolean get() = widget != HomeWidget.NONE || shortcuts.isNotEmpty()
}

internal object LauncherWidgetPolicy {
    const val MAX_SHORTCUTS = 4

    fun decode(widgetId: String?, shortcutIds: String?): LauncherWidgetConfig {
        val widget = HomeWidget.values().firstOrNull { it.id == widgetId } ?: HomeWidget.NONE
        val shortcuts = shortcutIds.orEmpty().split(',').mapNotNull { id ->
            HomeShortcut.values().firstOrNull { it.id == id }
        }.distinct().take(MAX_SHORTCUTS)
        return LauncherWidgetConfig(widget, shortcuts)
    }

    fun encode(config: LauncherWidgetConfig): String = config.shortcuts.distinct()
        .take(MAX_SHORTCUTS).joinToString(",") { it.id }

    fun canSave(shortcuts: List<HomeShortcut>) = shortcuts.distinct().size <= MAX_SHORTCUTS

    /** Preserve the selected order; newly enabled shortcuts join at the end. */
    fun selectedOrder(previous: List<HomeShortcut>, selected: List<HomeShortcut>): List<HomeShortcut> =
        (previous.filter { it in selected } + selected).distinct().take(MAX_SHORTCUTS)

    fun moveShortcut(order: List<HomeShortcut>, shortcut: HomeShortcut, delta: Int): List<HomeShortcut> {
        val index = order.indexOf(shortcut)
        if (index < 0 || (delta != -1 && delta != 1)) return order
        val target = index + delta
        if (target !in order.indices) return order
        return order.toMutableList().apply { add(target, removeAt(index)) }
    }

    fun shortcutGroups(): List<Pair<String, List<HomeShortcut>>> = listOf(
        "Celular e energia" to listOf(HomeShortcut.ENERGY, HomeShortcut.DEVICE, HomeShortcut.HEALTH, HomeShortcut.STORAGE),
        "Conectividade e Android" to listOf(HomeShortcut.INTERNET, HomeShortcut.BLUETOOTH, HomeShortcut.DISPLAY, HomeShortcut.SOUND),
        "Mapas e viagens" to listOf(HomeShortcut.MAPS, HomeShortcut.TRIPS),
        "Monitoramento e registros" to listOf(HomeShortcut.CAMERAS, HomeShortcut.MONITOR, HomeShortcut.HISTORY, HomeShortcut.GALLERY, HomeShortcut.STATISTICS),
        "Sistema e sincronização" to listOf(HomeShortcut.APP_SETTINGS, HomeShortcut.UPDATES, HomeShortcut.AL_SYSTEMS)
    )

    fun uptimeLabel(milliseconds: Long): String {
        val minutes = milliseconds.coerceAtLeast(0L) / 60_000L
        val days = minutes / 1440L
        val hours = minutes / 60L % 24L
        val rest = minutes % 60L
        return if (days > 0) "${days}d ${hours}h ${rest}min" else "${hours}h ${rest}min"
    }
}

internal object LauncherSyncWidgetText {
    fun summary(status: String?, confirmed: String?, pending: Boolean): String = buildString {
        append("AL Sistemas\n")
        append(status ?: "Configuração indisponível")
        append("\nÚltimo envio: ")
        append(confirmed ?: "não registrado")
        if (pending) append(" · pendente")
    }
}
