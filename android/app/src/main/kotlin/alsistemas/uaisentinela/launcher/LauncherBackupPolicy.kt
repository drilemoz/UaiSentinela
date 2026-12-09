package alsistemas.uaisentinela.launcher

/** Schema 1 includes only launcher-specific preference keys, never other app preferences. */
internal object LauncherBackupPolicy {
    const val MAX_BYTES = 262144
    const val SCHEMA = 1
    val sections = listOf("launcher_home", "launcher_names", "launcher_appearance", "launcher_widgets", "launcher_gestures")
    private val folderPrefKey = Regex("folder_(popup|order):[^\\p{Cntrl}]{1,128}")
    private val pageKey = Regex("favorites(?:_page_[1-4])?(?:_cells_v1)?")
    private val boolAppearance = setOf("showLabels", "showDock", "dockLabels", "dockBackground", "showBattery", "desktop", "systemWallpaper", "drawerLoop")
    private val intAppearance = setOf("iconSize", "homeColumns", "drawerColumns", "wallpaperShade", "drawerIconSize", "homeRows", "drawerRows", "dockIconSize", "homeGap", "drawerGap", "dockGap", "homeLabelSize", "drawerLabelSize", "dockLabelSize", "homeHorizontalMargin", "homeVerticalMargin", "pageIndicatorSize", "homeTileOpacity", "dockOpacity", "drawerOpacity", "folderOpacity", "homeHorizontalGap", "homeVerticalGap")
    private val stringAppearance = setOf("theme", "layoutStyle", "drawerMode", "iconPack", "drawerTransition", "pageIndicatorStyle", "pageIndicatorPosition", "pageIndicatorAlignment", "pageIndicatorVisibility", "homeDistribution", "homeTransition")
    fun allowed(section: String, key: String): Boolean = when(section) {
        "launcher_home" -> key in setOf("page_count", "selected_page", "dock", "folders", "loop_pages", LauncherDrawerFolderPolicy.HOME_MIGRATION, "drawer_folders_first") || pageKey.matches(key) || folderPrefKey.matches(key)
        "launcher_names" -> key in setOf("clock_visible", "clock_x", "clock_y", "clock_size") || key in LauncherClockStylePolicy.keys || LauncherIconOverridePolicy.validKey(key) || (key.startsWith("name:") && component(key.removePrefix("name:")))
        "launcher_appearance" -> key in boolAppearance || key in intAppearance || key in stringAppearance
        "launcher_widgets" -> key in setOf("widget", "shortcuts")
        "launcher_gestures" -> HomeDirection.values().any { it.name == key }
        else -> false
    }
    fun component(value: String): Boolean = value.length in 3..512 && value.count { it == '/' } == 1 &&
        value.split('/').all { part -> part.isNotBlank() && part.all { it.isLetterOrDigit() || it in "._$" } }
    fun validScalar(section: String, key: String, value: Any): Boolean {
        if (!allowed(section,key)) return false
        return when(section) {
            "launcher_home" -> when(key) {
                "page_count" -> value is Int && value in 1..5
                "selected_page" -> value is Int && value in 0..4
                "loop_pages", LauncherDrawerFolderPolicy.HOME_MIGRATION, "drawer_folders_first" -> value is Boolean
                else -> when {
                    key.startsWith("folder_popup:") -> value is Boolean
                    key.startsWith("folder_order:") -> value in listOf("AZ", "ZA", "USED", "RECENT", "MANUAL")
                    else -> value is String && value.length <= MAX_BYTES
                }
            }
            "launcher_names" -> when(key) {
                in LauncherClockStylePolicy.keys -> LauncherClockStylePolicy.valid(key, value)
                "clock_visible" -> value is Boolean
                "clock_x", "clock_y" -> value is Int && value in 0..LauncherClockPolicy.MAX_POSITION
                "clock_size" -> value is Int && value in LauncherClockPolicy.MIN_SIZE..LauncherClockPolicy.MAX_SIZE
                else -> value is String && if (LauncherIconOverridePolicy.validKey(key)) LauncherIconOverridePolicy.valid(value) else LauncherNamePolicy.normalize(value) == value
            }
            "launcher_appearance" -> when(key) {
                in boolAppearance -> value is Boolean
                "theme" -> value in listOf("inherit", "system", "light", "dark")
                "layoutStyle" -> value in listOf("panel", "compact")
                "iconSize", "drawerIconSize" -> value in LauncherGridPolicy.sizes
                "homeRows", "drawerRows" -> value in LauncherGridPolicy.rows
                "dockIconSize" -> value in LauncherGridPolicy.dockSizes
                "homeGap", "drawerGap", "dockGap" -> value in LauncherGridPolicy.gaps
                "homeHorizontalGap", "homeVerticalGap" -> value in LauncherGridPolicy.homeGaps
                "homeDistribution" -> value in LauncherGridPolicy.homeDistributions
                "homeHorizontalMargin", "homeVerticalMargin" -> value in LauncherLayoutPolicy.margins
                "homeLabelSize", "drawerLabelSize", "dockLabelSize" -> value in LauncherGridPolicy.labelSizes
                "homeTileOpacity" -> value in LauncherOpacityPolicy.home
                "dockOpacity" -> value in LauncherOpacityPolicy.dock
                "drawerOpacity" -> value in LauncherOpacityPolicy.drawer
                "folderOpacity" -> value in LauncherOpacityPolicy.folder
                "pageIndicatorSize" -> value in LauncherPageIndicatorPolicy.sizes
                "pageIndicatorStyle" -> value in LauncherPageIndicatorPolicy.styles
                "pageIndicatorPosition" -> value in LauncherPageIndicatorPolicy.positions
                "pageIndicatorAlignment" -> value in LauncherPageIndicatorPolicy.alignments
                "pageIndicatorVisibility" -> value in LauncherPageIndicatorPolicy.visibility
                "drawerTransition" -> value in LauncherGridPolicy.transitions
                "homeTransition" -> value in LauncherGridPolicy.transitions
                "drawerMode" -> value in LauncherGridPolicy.modes
                "iconPack" -> value is String && LauncherGridPolicy.validPack(value)
                "homeColumns", "drawerColumns" -> value in listOf(0,3,4,5,6)
                "wallpaperShade" -> value in listOf(0,20,35,55,70)
                else -> false
            }
            "launcher_widgets" -> value is String && value.length <= 256
            "launcher_gestures" -> value is String && HomeAction.values().any { it.name == value }
            else -> false
        }
    }
}
