package alsistemas.uaisentinela.launcher

/** Only background colors are composited; text, icons and touch targets stay opaque. */
internal object LauncherOpacityPolicy {
    const val AUTO = -1
    val home = listOf(0, 20, 40, 60, 80, 100)
    val dock = listOf(AUTO, 0, 20, 40, 60, 80, 100)
    val drawer = listOf(70, 80, 90, 100)
    val folder = listOf(85, 90, 95, 100)
    fun withOpacity(color: Int, percent: Int): Int = (color and 0x00FFFFFF) or
        (((percent.coerceIn(0, 100) * 255 + 50) / 100) shl 24)
    fun drawerWallpaper(desktop: Boolean, wallpaper: Boolean, inDrawer: Boolean, opacity: Int): Boolean =
        desktop && wallpaper && inDrawer && opacity in drawer && opacity < 100
    fun dockColor(configured: Int, wallpaper: Boolean, surface: Int): Int =
        if (configured !in dock || configured == AUTO) {
            if (wallpaper) LauncherWallpaperPolicy.dockColor() else surface
        } else withOpacity(if (wallpaper) 0xFF000000.toInt() else surface, configured)
    fun homeColor(configured: Int, wallpaper: Boolean, raised: Int, occupied: Boolean, inDrawer: Boolean): Int =
        if (inDrawer || !occupied || configured !in home || configured == 0) 0
        else withOpacity(if (wallpaper) 0xFF000000.toInt() else raised, configured)
    fun folderColor(surface: Int, configured: Int): Int = withOpacity(surface, configured.takeIf { it in folder } ?: 100)
}
