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

    /** Do not remove from the origin unless destination can accept the shortcut. */
    fun <T> transfer(origin: List<T>, destination: List<T>, item: T, limit: Int, move: Boolean): Pair<List<T>, List<T>>? {
        if (item in destination || destination.size >= limit || (move && item !in origin)) return null
        return (if (move) origin.filterNot { it == item } else origin) to (destination + item)
    }
}
