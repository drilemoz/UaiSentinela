package alsistemas.uaisentinela.launcher

/** Pure layout preferences: dimensions in dp; the upper pane uses measured pixels. */
internal object LauncherLayoutPolicy {
    val styles = listOf("panel", "compact")
    fun normalize(value: String?) = value?.takeIf { it in styles } ?: "panel"
    fun compact(style: String, heightDp: Int) = style == "compact" || heightDp in 1..599
    fun controlLimit(available: Int, compact: Boolean): Int =
        if (available <= 0) 0 else (available.toLong() * if (compact) 40 else 48).div(100).toInt().coerceAtLeast(1)
}
