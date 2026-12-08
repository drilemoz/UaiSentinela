package alsistemas.uaisentinela.launcher

import android.content.Context

/** Workspace-only settings. Legacy theme is retained for backup compatibility, not rendering. */
internal data class LauncherAppearance(
    val theme: String = "inherit", // legacy backup field, no longer applied
    val iconSize: Int = 44,
    val homeColumns: Int = 0,
    val drawerColumns: Int = 0,
    val showLabels: Boolean = true,
    val showDock: Boolean = true,
    val dockLabels: Boolean = true,
    val dockBackground: Boolean = false,
    val showBattery: Boolean = true,
    val layoutStyle: String = "panel",
    val desktop: Boolean = true,
    val systemWallpaper: Boolean = true,
    val wallpaperShade: Int = LauncherWallpaperPolicy.DEFAULT_SHADE,
    val drawerMode: String = "vertical",
    val drawerIconSize: Int = 44,
    val homeRows: Int = 0,
    val drawerRows: Int = 0,
    val iconPack: String = "",
    val dockIconSize: Int = 0,
    val homeGap: Int = 0,
    val drawerGap: Int = 0,
    val dockGap: Int = 0,
    val homeLabelSize: Int = 12,
    val drawerLabelSize: Int = 12,
    val dockLabelSize: Int = 11,
    val drawerTransition: String = "none",
    val homeHorizontalMargin: Int = LauncherLayoutPolicy.AUTO_MARGIN,
    val homeVerticalMargin: Int = LauncherLayoutPolicy.AUTO_MARGIN,
    val pageIndicatorStyle: String = "default",
    val pageIndicatorSize: Int = 14,
    val pageIndicatorPosition: String = "bottom",
    val pageIndicatorAlignment: String = "center",
    val pageIndicatorVisibility: String = "auto",
    val homeTileOpacity: Int = 0,
    val dockOpacity: Int = LauncherOpacityPolicy.AUTO,
    val drawerOpacity: Int = 100,
    val folderOpacity: Int = 100,
    val homeHorizontalGap: Int = LauncherGridPolicy.AUTO_HOME_GAP,
    val homeVerticalGap: Int = LauncherGridPolicy.AUTO_HOME_GAP,
    val homeDistribution: String = "legacy",
    val drawerLoop: Boolean = true,
    val homeTransition: String = "none",
) {
    fun save(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putString("theme", theme).putInt("iconSize", iconSize)
            .putInt("homeColumns", homeColumns).putInt("drawerColumns", drawerColumns)
            .putBoolean("showLabels", showLabels).putBoolean("showDock", showDock)
            .putBoolean("dockLabels", dockLabels).putBoolean("dockBackground", dockBackground)
            .putBoolean("showBattery", showBattery).putString("layoutStyle", layoutStyle)
            .putBoolean("desktop", desktop).putBoolean("systemWallpaper", systemWallpaper)
            .putInt("wallpaperShade", wallpaperShade).putString("drawerMode", drawerMode)
            .putInt("drawerIconSize", drawerIconSize).putInt("homeRows", homeRows)
            .putInt("drawerRows", drawerRows).putString("iconPack", iconPack)
            .putInt("dockIconSize", dockIconSize).putInt("homeGap", homeGap)
            .putInt("drawerGap", drawerGap).putInt("dockGap", dockGap)
            .putInt("homeLabelSize", homeLabelSize).putInt("drawerLabelSize", drawerLabelSize)
            .putInt("dockLabelSize", dockLabelSize).putString("drawerTransition", drawerTransition)
            .putInt("homeHorizontalMargin", homeHorizontalMargin).putInt("homeVerticalMargin", homeVerticalMargin)
            .putString("pageIndicatorStyle", pageIndicatorStyle).putInt("pageIndicatorSize", pageIndicatorSize)
            .putString("pageIndicatorPosition", pageIndicatorPosition).putString("pageIndicatorAlignment", pageIndicatorAlignment)
            .putString("pageIndicatorVisibility", pageIndicatorVisibility)
            .putInt("homeTileOpacity", homeTileOpacity).putInt("dockOpacity", dockOpacity)
            .putInt("drawerOpacity", drawerOpacity).putInt("folderOpacity", folderOpacity)
            .putInt("homeHorizontalGap", homeHorizontalGap).putInt("homeVerticalGap", homeVerticalGap)
            .putString("homeDistribution", homeDistribution)
            .putBoolean("drawerLoop", drawerLoop).putString("homeTransition", homeTransition).apply()
    }

    companion object {
        private const val FILE = "launcher_appearance"
        val themes = listOf("inherit", "system", "light", "dark")
        val sizes = LauncherGridPolicy.sizes
        val columns = listOf(0, 3, 4, 5, 6)

        fun read(context: Context): LauncherAppearance {
            val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            // Apply the requested transparent dock once to existing installations.
            // Future explicit choices (including restored preferences) remain respected.
            if (!prefs.contains("dock_transparency_v434")) {
                prefs.edit().putBoolean("dockBackground", false)
                    .putBoolean("dock_transparency_v434", true).apply()
            }
            fun integer(key: String, values: List<Int>, fallback: Int): Int =
                LauncherGridPolicy.option(runCatching { prefs.getInt(key, fallback) }.getOrDefault(fallback), values, fallback)
            fun choice(key: String, values: List<String>, fallback: String): String =
                runCatching { prefs.getString(key, fallback) }.getOrNull()?.takeIf { it in values } ?: fallback
            val legacyGap = integer("homeGap", LauncherGridPolicy.gaps, 0)
            val migratedGap = LauncherGridPolicy.migrateHomeGap(legacyGap)
            return LauncherAppearance(
                theme = runCatching { prefs.getString("theme", "inherit") }.getOrNull()
                    ?.takeIf { it in themes } ?: "inherit",
                iconSize = runCatching { prefs.getInt("iconSize", 44) }.getOrDefault(44)
                    .takeIf { it in sizes } ?: 44,
                homeColumns = runCatching { prefs.getInt("homeColumns", 0) }.getOrDefault(0)
                    .takeIf { it in columns } ?: 0,
                drawerColumns = runCatching { prefs.getInt("drawerColumns", 0) }.getOrDefault(0)
                    .takeIf { it in columns } ?: 0,
                showLabels = runCatching { prefs.getBoolean("showLabels", true) }.getOrDefault(true),
                showDock = runCatching { prefs.getBoolean("showDock", true) }.getOrDefault(true),
                dockLabels = runCatching { prefs.getBoolean("dockLabels", true) }.getOrDefault(true),
                dockBackground = runCatching { prefs.getBoolean("dockBackground", false) }.getOrDefault(false),
                showBattery = runCatching { prefs.getBoolean("showBattery", true) }.getOrDefault(true),
                desktop = runCatching { prefs.getBoolean("desktop", true) }.getOrDefault(true),
                systemWallpaper = runCatching { prefs.getBoolean("systemWallpaper", true) }.getOrDefault(true),
                wallpaperShade = LauncherWallpaperPolicy.normalize(runCatching { prefs.getInt("wallpaperShade", LauncherWallpaperPolicy.DEFAULT_SHADE) }.getOrNull()),
                drawerMode = runCatching { prefs.getString("drawerMode", "vertical") }.getOrNull()?.takeIf { it in LauncherGridPolicy.modes } ?: "vertical",
                drawerIconSize = runCatching { prefs.getInt("drawerIconSize", prefs.getInt("iconSize", 44)) }.getOrDefault(44).takeIf { it in sizes } ?: 44,
                homeRows = runCatching { prefs.getInt("homeRows", 0) }.getOrDefault(0).takeIf { it in LauncherGridPolicy.rows } ?: 0,
                drawerRows = runCatching { prefs.getInt("drawerRows", 0) }.getOrDefault(0).takeIf { it in LauncherGridPolicy.rows } ?: 0,
                iconPack = runCatching { prefs.getString("iconPack", "") }.getOrNull()?.takeIf(LauncherGridPolicy::validPack).orEmpty(),
                dockIconSize = integer("dockIconSize", LauncherGridPolicy.dockSizes, 0),
                homeGap = legacyGap,
                homeHorizontalGap = integer("homeHorizontalGap", LauncherGridPolicy.homeGaps, migratedGap),
                homeVerticalGap = integer("homeVerticalGap", LauncherGridPolicy.homeGaps, migratedGap),
                homeDistribution = choice("homeDistribution", LauncherGridPolicy.homeDistributions, "legacy"),
                drawerLoop = runCatching { prefs.getBoolean("drawerLoop", true) }.getOrDefault(true),
                homeTransition = choice("homeTransition", LauncherGridPolicy.transitions, "none"),
                drawerGap = integer("drawerGap", LauncherGridPolicy.gaps, 0),
                dockGap = integer("dockGap", LauncherGridPolicy.gaps, 0),
                homeLabelSize = integer("homeLabelSize", LauncherGridPolicy.labelSizes, 12),
                drawerLabelSize = integer("drawerLabelSize", LauncherGridPolicy.labelSizes, 12),
                dockLabelSize = integer("dockLabelSize", LauncherGridPolicy.labelSizes, 11),
                drawerTransition = runCatching { prefs.getString("drawerTransition", "none") }.getOrNull()
                    ?.takeIf { it in LauncherGridPolicy.transitions } ?: "none",
                homeHorizontalMargin = integer("homeHorizontalMargin", LauncherLayoutPolicy.margins, LauncherLayoutPolicy.AUTO_MARGIN),
                homeVerticalMargin = integer("homeVerticalMargin", LauncherLayoutPolicy.margins, LauncherLayoutPolicy.AUTO_MARGIN),
                pageIndicatorStyle = choice("pageIndicatorStyle", LauncherPageIndicatorPolicy.styles, "default"),
                pageIndicatorSize = integer("pageIndicatorSize", LauncherPageIndicatorPolicy.sizes, 14),
                pageIndicatorPosition = choice("pageIndicatorPosition", LauncherPageIndicatorPolicy.positions, "bottom"),
                pageIndicatorAlignment = choice("pageIndicatorAlignment", LauncherPageIndicatorPolicy.alignments, "center"),
                pageIndicatorVisibility = choice("pageIndicatorVisibility", LauncherPageIndicatorPolicy.visibility, "auto"),
                homeTileOpacity = integer("homeTileOpacity", LauncherOpacityPolicy.home, 0),
                dockOpacity = integer("dockOpacity", LauncherOpacityPolicy.dock, LauncherOpacityPolicy.AUTO),
                drawerOpacity = integer("drawerOpacity", LauncherOpacityPolicy.drawer, 100),
                folderOpacity = integer("folderOpacity", LauncherOpacityPolicy.folder, 100),
                layoutStyle = LauncherLayoutPolicy.normalize(runCatching { prefs.getString("layoutStyle", "panel") }.getOrNull()),
            )
        }

    }
}
