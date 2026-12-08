package alsistemas.uaisentinela.launcher

/** Scoped defaults: unrelated preferences and legacy theme survive a section reset. */
internal object LauncherAppearanceScope {
    enum class Scope(val title: String) { HOME("Tela inicial"), DRAWER("Gaveta de aplicativos"), DOCK("Dock"), ICONS("Pacote de ícones") }

    fun restore(current: LauncherAppearance, scope: Scope): LauncherAppearance {
        val defaults = LauncherAppearance()
        return when (scope) {
        Scope.HOME -> current.copy(iconSize = defaults.iconSize, homeColumns = defaults.homeColumns,
            homeRows = defaults.homeRows, homeGap = defaults.homeGap,
            homeHorizontalGap = defaults.homeHorizontalGap, homeVerticalGap = defaults.homeVerticalGap,
            homeDistribution = defaults.homeDistribution, homeTransition = defaults.homeTransition,
            homeHorizontalMargin = defaults.homeHorizontalMargin, homeVerticalMargin = defaults.homeVerticalMargin, showLabels = defaults.showLabels,
            pageIndicatorStyle = defaults.pageIndicatorStyle, pageIndicatorSize = defaults.pageIndicatorSize,
            pageIndicatorPosition = defaults.pageIndicatorPosition, pageIndicatorAlignment = defaults.pageIndicatorAlignment,
            pageIndicatorVisibility = defaults.pageIndicatorVisibility,
            homeTileOpacity = defaults.homeTileOpacity, folderOpacity = defaults.folderOpacity,
            homeLabelSize = defaults.homeLabelSize, layoutStyle = defaults.layoutStyle, desktop = defaults.desktop,
            showBattery = defaults.showBattery, systemWallpaper = defaults.systemWallpaper, wallpaperShade = defaults.wallpaperShade)
        Scope.DRAWER -> current.copy(drawerColumns = defaults.drawerColumns, drawerRows = defaults.drawerRows,
            drawerIconSize = defaults.drawerIconSize, drawerMode = defaults.drawerMode, drawerGap = defaults.drawerGap,
            drawerLabelSize = defaults.drawerLabelSize, drawerTransition = defaults.drawerTransition, drawerOpacity = defaults.drawerOpacity, drawerLoop = defaults.drawerLoop)
        Scope.DOCK -> current.copy(showDock = defaults.showDock, dockLabels = defaults.dockLabels, dockIconSize = defaults.dockIconSize,
            dockGap = defaults.dockGap, dockLabelSize = defaults.dockLabelSize, dockBackground = defaults.dockBackground, dockOpacity = defaults.dockOpacity)
        Scope.ICONS -> current.copy(iconPack = defaults.iconPack)
        }
    }
}
