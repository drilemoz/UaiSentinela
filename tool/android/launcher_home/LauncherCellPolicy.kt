package alsistemas.uaisentinela.launcher

/** Fixed logical slots; independent of the number of visible columns. */
internal object LauncherCellPolicy {
    fun <T : Any> restore(ordered: List<T>, stored: List<T?>, limit: Int): List<T?> {
        val valid = ordered.distinct().take(limit)
        val slots = stored.take(limit).toMutableList()
        while (slots.size < limit) slots.add(null)
        // The legacy membership list remains authoritative for upgrades and recovery.
        val seen = mutableSetOf<T>()
        for (i in slots.indices) {
            val item = slots[i]
            if (item != null && (item !in valid || !seen.add(item))) slots[i] = null
        }
        for (item in valid) if (item !in seen) {
            val empty = slots.indexOf(null)
            if (empty >= 0) { slots[empty] = item; seen.add(item) }
        }
        return slots
    }

    /** Legacy menu reordering keeps the occupied slots, but changes their order. */
    fun <T : Any> reorder(slots: List<T?>, ordered: List<T>, limit: Int): List<T?> {
        val next = restore(ordered, slots, limit).toMutableList()
        val valid = ordered.distinct().take(limit)
        var offset = 0
        for (i in next.indices) if (next[i] != null) next[i] = valid[offset++]
        return next
    }

    /** Move to a vacancy or swap. A new shortcut may only occupy a vacancy. */
    fun <T : Any> drop(slots: List<T?>, item: T, target: Int): List<T?>? {
        if (target !in slots.indices) return null
        val source = slots.indexOf(item)
        if (source == target) return slots
        val occupied = slots[target]
        if (source < 0 && occupied != null) return null
        val next = slots.toMutableList()
        if (source >= 0) next[source] = occupied
        next[target] = item
        return next
    }
}
