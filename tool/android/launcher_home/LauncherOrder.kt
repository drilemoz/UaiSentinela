package alsistemas.uaisentinela.launcher

/** Pure ordering policy; cross-list drops copy, never delete the origin. */
internal object LauncherOrder {
    fun <T> place(values: List<T>, item: T, anchor: T?, limit: Int): List<T>? {
        val old = values.indexOf(item)
        if (anchor == item) return values
        if (anchor != null && anchor !in values) return null
        if (old < 0 && values.size >= limit) return null
        val target = if (anchor == null) values.size else values.indexOf(anchor)
        val next = values.toMutableList()
        if (old >= 0) next.removeAt(old)
        next.add(target.coerceIn(0, next.size), item)
        return next
    }
}
