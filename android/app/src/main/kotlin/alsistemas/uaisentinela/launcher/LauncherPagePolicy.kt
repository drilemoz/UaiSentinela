package alsistemas.uaisentinela.launcher

/** Pure page rules; page zero keeps the legacy favorites preference key. */
internal object LauncherPagePolicy {
    const val MAX_PAGES = 5
    fun count(raw: Int) = raw.coerceIn(1, MAX_PAGES)
    fun selected(raw: Int, count: Int) = raw.coerceIn(0, this.count(count) - 1)
    fun key(page: Int): String {
        require(page in 0 until MAX_PAGES)
        return if (page == 0) "favorites" else "favorites_page_$page"
    }
    fun adjacent(page: Int, count: Int, delta: Int) =
        (selected(page, count) + delta.coerceIn(-1, 1)).coerceIn(0, this.count(count) - 1)
    fun canRemoveLast(count: Int, empty: Boolean) = count in 2..MAX_PAGES && empty

    // Page zero contains the legacy clock; leave it anchored until widgets share the grid.
    fun canRemove(page: Int, count: Int, empty: Boolean) =
        canRemoveLast(count, empty) && page in 1 until count

    fun moveOrder(count: Int, from: Int, to: Int): List<Int>? {
        if (count !in 2..MAX_PAGES || from !in 1 until count || to !in 1 until count || from == to) return null
        return (0 until count).toMutableList().apply { add(to, removeAt(from)) }
    }

    fun removeOrder(count: Int, page: Int): List<Int>? =
        if (canRemove(page, count, true)) (0 until count).filter { it != page } else null

    fun remapSelection(order: List<Int>, previous: Int): Int =
        order.indexOf(previous).takeIf { it >= 0 } ?: previous.coerceIn(0, order.lastIndex)

    fun step(page: Int, count: Int, delta: Int, loop: Boolean): Int {
        if (!loop) return adjacent(page, count, delta)
        val size = this.count(count)
        return (selected(page, size) + delta.coerceIn(-1, 1) + size) % size
    }

    /** Do not remove from the origin unless destination can accept the shortcut. */
    fun <T> transfer(origin: List<T>, destination: List<T>, item: T, limit: Int, move: Boolean): Pair<List<T>, List<T>>? {
        if (item in destination || destination.size >= limit || (move && item !in origin)) return null
        return (if (move) origin.filterNot { it == item } else origin) to (destination + item)
    }
}
