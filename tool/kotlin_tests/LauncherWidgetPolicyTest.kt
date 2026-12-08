package alsistemas.uaisentinela.launcher

fun main() {
    var count = 0
    fun verify(ok: Boolean) { check(ok) { "Widget case ${count + 1}" }; count++ }
    val defaults = LauncherWidgetPolicy.decode(null, null)
    verify(defaults == LauncherWidgetConfig())
    verify(!defaults.visible)
    verify(LauncherWidgetPolicy.decode("bad", "bad") == defaults)
    verify(LauncherWidgetPolicy.decode("device", null).visible)
    verify(LauncherWidgetPolicy.decode("uptime", "").widget == HomeWidget.UPTIME)
    verify(LauncherWidgetPolicy.decode("none", "energy").visible)
    val parsed = LauncherWidgetPolicy.decode("device", "internet,energy,internet,unknown,sound,storage,display")
    verify(parsed.shortcuts == listOf(HomeShortcut.INTERNET, HomeShortcut.ENERGY, HomeShortcut.SOUND, HomeShortcut.STORAGE))
    verify(LauncherWidgetPolicy.encode(parsed) == "internet,energy,sound,storage")
    verify(LauncherWidgetPolicy.decode(parsed.widget.id, LauncherWidgetPolicy.encode(parsed)) == parsed)
    verify(LauncherWidgetPolicy.canSave(parsed.shortcuts))
    verify(!LauncherWidgetPolicy.canSave(HomeShortcut.values().toList()))
    verify(LauncherWidgetPolicy.canSave(List(5) { HomeShortcut.ENERGY }))
    verify(LauncherWidgetPolicy.encode(LauncherWidgetConfig(HomeWidget.NONE, HomeShortcut.values().toList())).split(',').size == 4)
    verify(LauncherWidgetPolicy.uptimeLabel(-1L) == "0h 0min")
    verify(LauncherWidgetPolicy.uptimeLabel(59_999L) == "0h 0min")
    verify(LauncherWidgetPolicy.uptimeLabel(60_000L) == "0h 1min")
    verify(LauncherWidgetPolicy.uptimeLabel(3_720_000L) == "1h 2min")
    verify(LauncherWidgetPolicy.uptimeLabel(90_120_000L) == "1d 1h 2min")
    val energy = LauncherWidgetPolicy.decode("energy", "energy")
    verify(energy.widget == HomeWidget.ENERGY && energy.visible)
    verify(energy.shortcuts == listOf(HomeShortcut.ENERGY))
    verify(LauncherWidgetPolicy.decode(energy.widget.id, LauncherWidgetPolicy.encode(energy)) == energy)
    println("$count verificações LauncherWidgetPolicy aprovadas")
}
