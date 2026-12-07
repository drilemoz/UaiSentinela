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
) {
    fun save(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putString("theme", theme).putInt("iconSize", iconSize)
            .putInt("homeColumns", homeColumns).putInt("drawerColumns", drawerColumns)
            .putBoolean("showLabels", showLabels).putBoolean("showDock", showDock)
            .putBoolean("dockLabels", dockLabels).putBoolean("dockBackground", dockBackground)
            .putBoolean("showBattery", showBattery).putString("layoutStyle", layoutStyle)
            .putBoolean("desktop", desktop).putBoolean("systemWallpaper", systemWallpaper)
            .putInt("wallpaperShade", wallpaperShade).apply()
    }

    companion object {
        private const val FILE = "launcher_appearance"
        val themes = listOf("inherit", "system", "light", "dark")
        val sizes = listOf(36, 44, 52, 56)
        val columns = listOf(0, 3, 4, 5, 6)

        fun read(context: Context): LauncherAppearance {
            val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            // Apply the requested transparent dock once to existing installations.
            // Future explicit choices (including restored preferences) remain respected.
            if (!prefs.contains("dock_transparency_v434")) {
                prefs.edit().putBoolean("dockBackground", false)
                    .putBoolean("dock_transparency_v434", true).apply()
            }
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
                layoutStyle = LauncherLayoutPolicy.normalize(runCatching { prefs.getString("layoutStyle", "panel") }.getOrNull()),
            )
        }

        /** Preserve a usable tile width even in landscape, split screen or large icon mode. */
        fun effectiveColumns(requested: Int, width: Int, tileWidth: Int, spacing: Int): Int {
            if (requested == 0 || width <= 0) return 0
            val capacity = ((width + spacing) / (tileWidth + spacing).coerceAtLeast(1)).coerceAtLeast(1)
            return requested.coerceIn(1, capacity)
        }
    }
}
