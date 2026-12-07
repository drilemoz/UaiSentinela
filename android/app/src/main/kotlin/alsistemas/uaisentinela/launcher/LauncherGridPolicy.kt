package alsistemas.uaisentinela.launcher

/** Layout only: the stored logical slot ids are never rewritten on grid changes. */
internal object LauncherGridPolicy {
    val modes = listOf("vertical", "horizontal", "list")
    val sizes = listOf(32, 36, 40, 44, 48, 52, 56, 60, 64)
    val dockSizes = listOf(0) + sizes
    val gaps = listOf(0, 2, 4, 6, 8, 12)
    val labelSizes = (10..16).toList()
    val transitions = listOf("none", "fade")
    fun option(value: Int, options: List<Int>, fallback: Int): Int =
        value.takeIf { it in options } ?: fallback
    fun dockSize(requested: Int, home: Int): Int =
        if (requested in sizes) requested else home.coerceIn(32, 48)
    fun spacing(requested: Int, fallback: Int): Int =
        if (requested in gaps && requested > 0) requested else fallback
    val rows = listOf(0, 3, 4, 5, 6, 7, 8)
    fun columns(requested: Int, width: Int, tile: Int, gap: Int): Int {
        val capacity = ((width.coerceAtLeast(0) + gap) / (tile + gap).coerceAtLeast(1)).coerceAtLeast(1)
        return if (requested == 0) capacity else requested.coerceIn(1, capacity)
    }
    fun paddedCount(slots: Int, columns: Int): Int {
        val c = columns.coerceAtLeast(1)
        return ((slots.coerceAtLeast(0) + c - 1) / c) * c
    }
    fun logical(display: Int, slots: Int, columns: Int): Int {
        val c = columns.coerceAtLeast(1)
        val count = paddedCount(slots, c)
        if (display !in 0 until count) return -1
        val index = (count / c - 1 - display / c) * c + display % c
        return if (index < slots) index else -1
    }
    fun pageSize(columns: Int, height: Int, tile: Int, gap: Int): Int =
        columns.coerceAtLeast(1) * ((height.coerceAtLeast(0) + gap) / (tile + gap).coerceAtLeast(1)).coerceAtLeast(1)
    /** Pixels throughout. Explicit rows use compact labels before shrinking icons. */
    data class DrawerRows(val rows: Int, val height: Int, val icon: Int, val lines: Int, val padding: Int)
    fun drawerRows(requested: Int, height: Int, gap: Int, icon: Int, minIcon: Int,
                   lineHeight: Int, padding: Int, minTouch: Int): DrawerRows {
        val h = height.coerceAtLeast(0)
        val g = gap.coerceAtLeast(0)
        val i = icon.coerceAtLeast(1)
        val small = minIcon.coerceIn(1, i)
        val line = lineHeight.coerceAtLeast(1)
        val pad = padding.coerceAtLeast(0)
        val touch = minTouch.coerceAtLeast(1)
        fun minimum(size: Int, lines: Int) = maxOf(touch, size + line * lines + pad * 2)
        val natural = minimum(i, 2)
        fun capacity(cell: Int) = ((h + g) / (cell + g)).coerceAtLeast(1)
        val target = if (requested > 0) requested.coerceAtMost(capacity(minimum(small, 1))) else capacity(natural)
        val budget = ((h - g * (target - 1)) / target).coerceAtLeast(0)
        // Prefer full-size icons and two lines, then one line; shrink only if necessary.
        val lines = if (budget >= natural || requested == 0) 2 else 1
        val size = if (requested == 0 || budget >= minimum(i, lines)) i
            else (budget - line * lines - pad * 2).coerceIn(small, i)
        return DrawerRows(target, maxOf(budget, minimum(size, lines)), size, lines, pad)
    }
    fun pageCount(total: Int, size: Int) = ((total.coerceAtLeast(0) + size.coerceAtLeast(1) - 1) / size.coerceAtLeast(1)).coerceAtLeast(1)
    fun validPack(value: String) = value.isEmpty() || (value.length <= 255 && value.split('.').size >= 2 && value.split('.').all { part -> part.isNotEmpty() && part.first().isLetter() && part.all { it.isLetterOrDigit() || it == '_' } })
}
