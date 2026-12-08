package alsistemas.uaisentinela.launcher

fun main() {
    var count = 0
    fun verify(value: Boolean) { check(value) { "Case ${count + 1}" }; count++ }
    val modules = LauncherModule.values()
    verify(modules.size == 15)
    verify(modules.map { it.id }.distinct().size == modules.size)
    LauncherModuleRequest.clear()
    verify(LauncherModuleRequest.take(0L) == null)
    for (module in modules) {
        LauncherModuleRequest.offer(module, 100L)
        verify(LauncherModuleRequest.take(101L) == module.id)
        verify(LauncherModuleRequest.take(102L) == null)
    }
    LauncherModuleRequest.offer(LauncherModule.MAPS, 10L)
    LauncherModuleRequest.offer(LauncherModule.HISTORY, 11L)
    verify(LauncherModuleRequest.take(12L) == "history")
    LauncherModuleRequest.offer(LauncherModule.DEVICE, 100L)
    verify(LauncherModuleRequest.take(120_100L) == "device")
    LauncherModuleRequest.offer(LauncherModule.DEVICE, 100L)
    verify(LauncherModuleRequest.take(120_101L) == null)
    LauncherModuleRequest.offer(LauncherModule.HEALTH, 100L)
    verify(LauncherModuleRequest.take(99L) == null)
    LauncherModuleRequest.offer(LauncherModule.HEALTH, 100L)
    LauncherModuleRequest.clear()
    verify(LauncherModuleRequest.take(101L) == null)
    val config = LauncherWidgetPolicy.decode("device", "module_maps,module_trips,module_maps,module_health,energy,module_history")
    verify(config.shortcuts == listOf(HomeShortcut.MAPS, HomeShortcut.TRIPS, HomeShortcut.HEALTH, HomeShortcut.ENERGY))
    verify(LauncherWidgetPolicy.decode(config.widget.id, LauncherWidgetPolicy.encode(config)) == config)
    // Preserve the seven previous shortcut IDs and the new monitor shortcut.
    verify(HomeShortcut.values().mapNotNull { it.module }.toSet() == setOf(
        LauncherModule.MAPS, LauncherModule.TRIPS, LauncherModule.CAMERAS,
        LauncherModule.HISTORY, LauncherModule.DEVICE, LauncherModule.SETTINGS, LauncherModule.HEALTH, LauncherModule.MONITOR, LauncherModule.GALLERY, LauncherModule.STATISTICS
    ))
    verify(LauncherWidgetPolicy.decode("none", "module_unknown").shortcuts.isEmpty())
    println("$count verificações de módulos aprovadas")
}
