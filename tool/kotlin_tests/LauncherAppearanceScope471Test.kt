package alsistemas.uaisentinela.launcher

/** Actual appearance model; no Android UI or preference IO is exercised. */
fun main() {
    val d = LauncherAppearance()
    val h = d.copy(iconSize = 60, homeColumns = 5, homeRows = 7, homeGap = 12, showLabels = false,
        homeLabelSize = 16, homeHorizontalMargin = 0, homeVerticalMargin = 24, layoutStyle = "compact", desktop = false, showBattery = false,
        systemWallpaper = false, wallpaperShade = 20)
    val o = d.copy(drawerColumns = 6, drawerRows = 8, drawerIconSize = 64, drawerMode = "list",
        drawerGap = 8, drawerLabelSize = 15, drawerTransition = "fade", showDock = false,
        dockLabels = false, dockIconSize = 56, dockGap = 6, dockLabelSize = 14,
        dockBackground = true, iconPack = "test.icons")
    val both = h.copy(theme = "dark", drawerColumns = o.drawerColumns, drawerRows = o.drawerRows,
        drawerIconSize = o.drawerIconSize, drawerMode = o.drawerMode, drawerGap = o.drawerGap,
        drawerLabelSize = o.drawerLabelSize, drawerTransition = o.drawerTransition, showDock = o.showDock,
        dockLabels = o.dockLabels, dockIconSize = o.dockIconSize, dockGap = o.dockGap,
        dockLabelSize = o.dockLabelSize, dockBackground = o.dockBackground, iconPack = o.iconPack)
    var cases = 0
    fun verify(ok: Boolean) { check(ok) { "Case ${cases + 1}" }; cases++ }
    val home = LauncherAppearanceScope.Scope.HOME
    val drawer = LauncherAppearanceScope.Scope.DRAWER
    val dock = LauncherAppearanceScope.Scope.DOCK
    val icons = LauncherAppearanceScope.Scope.ICONS
    verify(LauncherAppearanceScope.restore(both, home) == o.copy(theme = "dark"))
    val noDrawer = both.copy(drawerColumns = d.drawerColumns, drawerRows = d.drawerRows,
        drawerIconSize = d.drawerIconSize, drawerMode = d.drawerMode, drawerGap = d.drawerGap,
        drawerLabelSize = d.drawerLabelSize, drawerTransition = d.drawerTransition)
    val noDock = both.copy(showDock = d.showDock, dockLabels = d.dockLabels, dockIconSize = d.dockIconSize,
        dockGap = d.dockGap, dockLabelSize = d.dockLabelSize, dockBackground = d.dockBackground)
    verify(LauncherAppearanceScope.restore(both, drawer) == noDrawer)
    verify(LauncherAppearanceScope.restore(both, dock) == noDock)
    verify(LauncherAppearanceScope.restore(both, icons) == both.copy(iconPack = d.iconPack))
    for (scope in LauncherAppearanceScope.Scope.values()) {
        verify(LauncherAppearanceScope.restore(d, scope) == d)
        val first = LauncherAppearanceScope.restore(both, scope)
        verify(LauncherAppearanceScope.restore(first, scope) == first)
        val rest = LauncherAppearanceScope.Scope.values().filter { it != scope }
        verify(rest.fold(first, LauncherAppearanceScope::restore) == d.copy(theme = "dark"))
        verify(rest.reversed().fold(first, LauncherAppearanceScope::restore) == d.copy(theme = "dark"))
    }
    println("$cases verificações de restauração por seção aprovadas")
}
