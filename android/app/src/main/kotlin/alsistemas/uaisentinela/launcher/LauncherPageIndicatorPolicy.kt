package alsistemas.uaisentinela.launcher

/** HOME-only display preferences; pagination and selected page stay in LauncherPagePolicy. */
internal object LauncherPageIndicatorPolicy {
    val styles = listOf("default", "dots", "number", "both")
    val sizes = listOf(12, 14, 16, 18, 20)
    val positions = listOf("bottom", "top")
    val alignments = listOf("center", "start", "end")
    val visibility = listOf("auto", "always", "hidden")

    fun visible(mode: String, desktop: Boolean, count: Int, organizing: Boolean): Boolean =
        organizing || when (mode) {
            "always" -> true
            "hidden" -> false
            else -> !desktop || LauncherPagePolicy.count(count) > 1
        }

    fun text(style: String, desktop: Boolean, page: Int, count: Int): String {
        val size = LauncherPagePolicy.count(count)
        val selected = LauncherPagePolicy.selected(page, size)
        val number = "${selected + 1}/$size"
        val dots = (0 until size).joinToString(" ") { if (it == selected) "●" else "○" }
        return when (style) {
            "dots" -> dots
            "number" -> number
            "both" -> "$number · $dots"
            else -> if (desktop) dots else "Página $number · $dots"
        }
    }

    fun aboveGrid(position: String, drawer: Boolean) = !drawer && position == "top"
}
