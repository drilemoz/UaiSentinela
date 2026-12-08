package alsistemas.uaisentinela.launcher

/** Layout only: the stored logical slot ids are never rewritten on grid changes. */
internal object LauncherGridPolicy {
    val modes = listOf("vertical", "horizontal", "list")
    val sizes = listOf(32, 36, 40, 44, 48, 52, 56, 60, 64)
    val dockSizes = listOf(0) + sizes
    val gaps = listOf(0, 2, 4, 6, 8, 12)
    // Separate axes: -1 is automatic, unlike explicit zero. Old homeGap is migrated on read.
    const val AUTO_HOME_GAP = -1
    val homeGaps = listOf(AUTO_HOME_GAP) + gaps + listOf(16, 20, 24)
    val homeDistributions = listOf("legacy", "compact", "fit")
    fun migrateHomeGap(old: Int) = if (old in gaps && old > 0) old else AUTO_HOME_GAP
    fun homeSpacing(requested: Int, fallback: Int): Int =
        if (requested in homeGaps && requested >= 0) requested else fallback
    // Only the desktop grid uses the new distribution. Keep full-size icons and two-line labels.
    fun homeRowHeight(mode: String, requested: Int, height: Int, gap: Int, slots: Int,
                      columns: Int, minimum: Int, legacyMinimum: Int): Int {
        val h = height.coerceAtLeast(0)
        val g = gap.coerceAtLeast(0)
        val min = minimum.coerceAtLeast(1)
        if (mode == "compact") return min
        if (mode != "fit") return if (requested > 0 && h > 0)
            maxOf(legacyMinimum, (h - g * (requested - 1)) / requested) else legacyMinimum
        val totalRows = (paddedCount(slots, columns) / columns.coerceAtLeast(1)).coerceAtLeast(1)
        val capacity = ((h + g) / (min + g)).coerceAtLeast(1)
        val target = minOf(totalRows, capacity, if (requested > 0) requested else totalRows)
        return maxOf(min, (h - g * (target - 1)) / target)
    }
    val labelSizes = (10..16).toList()
    val transitions = listOf("none", "fade", "slide", "zoom")
    data class DrawerMotion(val alpha: Float, val offsetDp: Int, val scale: Float, val durationMs: Long)
    /** No delayed state commits. Page changes retain the existing fade-only behavior. */
    fun drawerMotion(style: String, opening: Boolean, pageChange: Boolean,
                     ready: Boolean, animationsEnabled: Boolean): DrawerMotion? {
        if (!ready || !animationsEnabled) return null
        if (pageChange) return if (style == "fade") DrawerMotion(0.55f, 0, 1f, 150L) else null
        return when (style) {
            "fade" -> DrawerMotion(0.55f, 0, 1f, 150L)
            "slide" -> DrawerMotion(0.8f, if (opening) 16 else -12, 1f, 180L)
            "zoom" -> DrawerMotion(0.75f, 0, if (opening) 0.96f else 0.98f, 180L)
            else -> null
        }
    }
    /** Drawer count is not capped by the HOME limit of five pages. */
    fun drawerStep(page: Int, count: Int, delta: Int, loop: Boolean): Int {
        val size = count.coerceAtLeast(1)
        val current = page.coerceIn(0, size - 1)
        return when (delta.coerceIn(-1, 1)) {
            -1 -> if (current > 0) current - 1 else if (loop) size - 1 else 0
            1 -> if (current < size - 1) current + 1 else if (loop) 0 else current
            else -> current
        }
    }
    /** A new gesture must start at an edge; short lists never wrap. */
    fun verticalLoopEdge(enabled: Boolean, canUp: Boolean, canDown: Boolean): Int = when {
        !enabled || canUp == canDown -> 0
        canUp -> 1 // at bottom: next gesture up goes to first
        else -> -1 // at top: next gesture down goes to last
    }
    fun verticalLoopTarget(edge: Int, direction: Int, count: Int, canUp: Boolean, canDown: Boolean): Int? {
        if (count < 2 || edge == 0 || edge != direction || edge != verticalLoopEdge(true, canUp, canDown)) return null
        return if (edge == 1) 0 else count - 1
    }
    /** Small directional entry on the target grid; no delayed page commit. */
    data class PageMotion(val alpha: Float, val offsetDp: Int, val scale: Float, val durationMs: Long)
    fun pageMotion(style: String, direction: Int, ready: Boolean, enabled: Boolean): PageMotion? {
        if (!ready || !enabled || direction == 0) return null
        return when (style) {
            "fade" -> PageMotion(0.55f, 0, 1f, 150L)
            "slide" -> PageMotion(0.85f, if (direction > 0) 24 else -24, 1f, 180L)
            "zoom" -> PageMotion(0.8f, 0, 0.97f, 180L)
            else -> null
        }
    }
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
    /** Search scrolls vertically. Keep the chosen icon size and two full label lines
     * independent of the keyboard height; no page capacity calculation is needed. */
    fun searchRows(icon: Int, lineHeight: Int, padding: Int, minTouch: Int): DrawerRows {
        val i = icon.coerceAtLeast(1)
        val pad = padding.coerceAtLeast(0)
        val h = maxOf(minTouch.coerceAtLeast(1), i + lineHeight.coerceAtLeast(1) * 2 + pad * 2)
        return DrawerRows(1, h, i, 2, pad)
    }
    fun pageCount(total: Int, size: Int) = ((total.coerceAtLeast(0) + size.coerceAtLeast(1) - 1) / size.coerceAtLeast(1)).coerceAtLeast(1)
    fun validPack(value: String) = value.isEmpty() || (value.length <= 255 && value.split('.').size >= 2 && value.split('.').all { part -> part.isNotEmpty() && part.first().isLetter() && part.all { it.isLetterOrDigit() || it == '_' } })
}
