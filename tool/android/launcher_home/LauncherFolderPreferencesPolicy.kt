package alsistemas.uaisentinela.launcher

import java.text.Collator

/** Pure presentation policy: never mutates membership or manual ordering. */
internal object LauncherFolderPreferencesPolicy {
    enum class Order(val label: String) { AZ("A–Z"), ZA("Z–A"), USED("Mais usados"), RECENT("Recentes"), MANUAL("Manual") }
    data class Usage(val count: Long = 0, val last: Long = 0)
    fun order(value: String?, manual: Boolean): Order = Order.values().firstOrNull { it.name == value && (manual || it != Order.MANUAL) } ?: if (manual) Order.MANUAL else Order.AZ
    fun <T> sorted(items: List<T>, order: Order, key: (T) -> String, label: (T) -> String,
                   usage: (String) -> Usage): List<T> {
        if (order == Order.MANUAL) return items.toList()
        val collator = Collator.getInstance()
        val metrics = items.associate { key(it) to usage(key(it)) }
        return items.sortedWith { a, b ->
            val x = metrics.getValue(key(a)); val y = metrics.getValue(key(b))
            val alphabetical = collator.compare(label(a), label(b)).takeIf { it != 0 } ?: key(a).compareTo(key(b))
            when (order) {
                Order.ZA -> -alphabetical
                Order.USED -> y.count.compareTo(x.count).takeIf { it != 0 } ?: alphabetical
                Order.RECENT -> y.last.compareTo(x.last).takeIf { it != 0 } ?: alphabetical
                else -> alphabetical
            }
        }
    }
    fun next(previous: Usage, now: Long) = Usage(previous.count.coerceIn(0, Long.MAX_VALUE - 1) + 1, now.coerceAtLeast(previous.last))
    fun popupHeightDp(size: Int, columns: Int, availableDp: Int, rowDp: Int = 104, gapDp: Int = 6,
                      chromeDp: Int = 96): Int {
        val count = size.coerceAtLeast(1)
        val c = columns.coerceAtLeast(1)
        val rows = (count - 1) / c + 1
        val row = rowDp.coerceAtLeast(1)
        val gap = gapDp.coerceAtLeast(0)
        val budget = (availableDp - chromeDp.coerceAtLeast(0)).coerceAtLeast(1)
        val visible = minOf(rows, (budget + gap) / (row + gap))
        return if (visible == 0) budget else visible * row + (visible - 1) * gap
    }
}
