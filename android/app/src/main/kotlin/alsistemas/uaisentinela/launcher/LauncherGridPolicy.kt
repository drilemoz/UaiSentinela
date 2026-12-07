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
    fun pageCount(total: Int, size: Int) = ((total.coerceAtLeast(0) + size.coerceAtLeast(1) - 1) / size.coerceAtLeast(1)).coerceAtLeast(1)
    fun validPack(value: String) = value.isEmpty() || (value.length <= 255 && value.split('.').size >= 2 && value.split('.').all { part -> part.isNotEmpty() && part.first().isLetter() && part.all { it.isLetterOrDigit() || it == '_' } })
}
