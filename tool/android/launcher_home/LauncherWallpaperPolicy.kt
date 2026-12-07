package alsistemas.uaisentinela.launcher

/** Only the desktop is translucent; the Android compositor owns the wallpaper. */
internal object LauncherWallpaperPolicy {
    const val DEFAULT_SHADE = 55
    val shades = listOf(0, 20, 35, 55, 70)
    fun normalize(value: Int?): Int = value?.takeIf { it in shades } ?: DEFAULT_SHADE
    fun visible(desktop: Boolean, enabled: Boolean, drawer: Boolean): Boolean = desktop && enabled && !drawer
    fun scrim(percent: Int): Int = ((normalize(percent) * 255 + 50) / 100) shl 24
    fun dockColor(): Int = 0x66000000
}
