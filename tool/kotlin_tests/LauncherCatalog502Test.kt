package alsistemas.uaisentinela.launcher

fun main() {
    val entries = LauncherModuleCatalog.entries
    check(entries.size == 17)
    check(entries.map { it.id }.toSet().size == entries.size)
    check(ModuleGroup.values().flatMap { LauncherModuleCatalog.inGroup(it) }.toSet() == entries.toSet())
    for (entry in entries) {
        check(LauncherModuleCatalog.find(entry.id) == entry)
        check(entry.label.isNotBlank() && entry.description.isNotBlank() && entry.symbol.isNotBlank())
    }
    check(LauncherModuleCatalog.find("unknown") == null)
    check(LauncherModuleCatalog.find("MAPS") == null)
    check(LauncherModuleCatalog.find("energy") == ModuleEntry.Native(NativeModule.ENERGY))
    check(LauncherModuleCatalog.find("al_systems") == ModuleEntry.Native(NativeModule.AL_SYSTEMS))
    check(LauncherModuleCatalog.find("monitor") == ModuleEntry.Flutter(LauncherModule.MONITOR))
    check(HomeShortcut.values().map { it.id } == listOf("energy", "updates", "internet", "bluetooth", "display", "sound", "storage", "module_maps", "module_trips", "module_cameras", "module_history", "module_device", "module_settings", "module_health", "al_systems", "module_monitor", "module_gallery", "module_statistics"))
    check(LauncherWidgetPolicy.encode(LauncherWidgetPolicy.decode("device", "energy,al_systems,updates,module_maps")) == "energy,al_systems,updates,module_maps")
    println("Catálogo, grupos, tipos e atalhos persistidos aprovados")
}
