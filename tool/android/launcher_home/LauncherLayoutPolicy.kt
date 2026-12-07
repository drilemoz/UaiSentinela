package alsistemas.uaisentinela.launcher

/** Pure layout preferences: dimensions in dp; the upper pane uses measured pixels. */
internal object LauncherLayoutPolicy {
    val styles = listOf("panel", "compact")
    fun normalize(value: String?) = value?.takeIf { it in styles } ?: "panel"
    fun compact(style: String, heightDp: Int) = style == "compact" || heightDp in 1..599
    fun horizontalMargin(desktop: Boolean, drawer: Boolean, compact: Boolean): Int =
        if (desktop && !drawer) 4 else if (compact) 12 else 16
    const val AUTO_MARGIN = -1
    val margins = listOf(AUTO_MARGIN, 0, 2, 4, 6, 8, 12, 16, 20, 24)
    fun normalizeMargin(value: Int) = value.takeIf { it in margins } ?: AUTO_MARGIN
    fun horizontalMargin(desktop: Boolean, drawer: Boolean, compact: Boolean, requested: Int): Int =
        if (desktop && !drawer && normalizeMargin(requested) != AUTO_MARGIN) requested
        else horizontalMargin(desktop, drawer, compact)
    fun verticalMargin(desktop: Boolean, drawer: Boolean, compact: Boolean, requested: Int): Int =
        if (desktop && !drawer && normalizeMargin(requested) != AUTO_MARGIN) requested
        else if (compact) 6 else 10
    fun controlLimit(available: Int, compact: Boolean): Int =
        if (available <= 0) 0 else (available.toLong() * if (compact) 40 else 48).div(100).toInt().coerceAtLeast(1)
}
