package alsistemas.uaisentinela.launcher

/** Widget rectangles use logical slots counted from the bottom, just like HOME shortcuts. */
internal object LauncherWidgetGridPolicy {
    const val SLOTS = 24
    const val MAX_SPAN = 4
    data class Cell(val slot: Int, val columns: Int, val wide: Int, val tall: Int) {
        fun valid() = slots(this, columns) != null
    }
    fun slots(cell: Cell, columns: Int): Set<Int>? {
        if (columns !in 1..SLOTS || cell.columns != columns || cell.slot !in 0 until SLOTS ||
            cell.wide !in 1..MAX_SPAN || cell.tall !in 1..MAX_SPAN ||
            cell.slot % columns + cell.wide > columns) return null
        val result = (0 until cell.tall).flatMap { row -> (0 until cell.wide).map { col -> cell.slot + row * columns + col } }
        return result.takeIf { it.all { slot -> slot in 0 until SLOTS } }?.toSet()
    }
    /** Existing shortcuts (including unavailable ones) always win. First eligible widget wins conflicts. */
    fun resolve(occupied: Set<Int>, columns: Int, requests: List<Pair<Int, Cell>>): Map<Int, Set<Int>> {
        val used = occupied.toMutableSet()
        val result = linkedMapOf<Int, Set<Int>>()
        for ((id, cell) in requests) {
            val cells = slots(cell, columns) ?: continue
            if (id <= 0 || id in result || cells.any { it in used }) continue
            result[id] = cells; used.addAll(cells)
        }
        return result
    }
    fun choices(occupied: Set<Int>, columns: Int, wide: Int, tall: Int): List<Cell> =
        (0 until SLOTS).map { Cell(it, columns, wide, tall) }.filter { cell ->
            slots(cell, columns)?.none { it in occupied } == true
        }
    data class Rect(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        val width get() = right - left
        val height get() = bottom - top
    }
    fun rectangle(cells: Set<Int>, visible: Map<Int, Rect>, viewport: Rect): Rect? {
        if (cells.isEmpty()) return null
        val bounds = cells.map { visible[it] ?: return null }
        if (bounds.any { it.width <= 0 || it.height <= 0 }) return null
        val result = Rect(bounds.minOf { it.left }, bounds.minOf { it.top }, bounds.maxOf { it.right }, bounds.maxOf { it.bottom })
        return result.takeIf { it.left >= viewport.left && it.top >= viewport.top && it.right <= viewport.right && it.bottom <= viewport.bottom }
    }
    /** Nearest valid measured rectangle, retaining the bottom-left anchor for resize. */
    fun snap(initial: Cell, origin: Rect, candidates: Map<Cell, Rect>, dx: Float, dy: Float,
             resizeRight: Boolean, resizeTop: Boolean): Cell {
        if (!dx.isFinite() || !dy.isFinite()) return initial
        val resize = resizeRight || resizeTop
        val eligible = candidates.filterKeys { cell ->
            if (resize) cell.slot == initial.slot && (!resizeRight || cell.tall == initial.tall || resizeTop) &&
                (!resizeTop || cell.wide == initial.wide || resizeRight)
            else cell.wide == initial.wide && cell.tall == initial.tall
        }
        return eligible.minByOrNull { (_, rect) ->
            val x = if (resize) rect.right - origin.right - if (resizeRight) dx else 0f else rect.left - origin.left - dx
            val y = if (resize) rect.top - origin.top - if (resizeTop) dy else 0f else rect.top - origin.top - dy
            x * x + y * y
        }?.key ?: initial
    }
    fun fits(width: Int, height: Int, minWidth: Int, minHeight: Int, maxWidth: Int, maxHeight: Int): Boolean =
        width > 0 && height > 0 && width >= minWidth && height >= minHeight &&
            (maxWidth <= 0 || width <= maxWidth) && (maxHeight <= 0 || height <= maxHeight)
}
