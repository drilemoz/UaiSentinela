package alsistemas.uaisentinela.launcher

/** A folder occupies a normal logical slot. The token is never an app launch target. */
internal object LauncherWorkspaceFolderPolicy {
    const val PACKAGE = "alsistemas.uaisentinela.folder"
    const val HOVER_MS = 450L
    fun token(id: String): String = "$PACKAGE/Folder_$id"
    fun nextName(folders: List<LauncherFolder>): String = generateSequence(1) { it + 1 }
        .map { if (it == 1) "Pasta" else "Pasta $it" }
        .first { name -> folders.none { it.name.equals(name, true) } }

    data class Plan<T>(val slots: List<T?>, val members: List<T>)

    /** Source removal and destination replacement are planned together, never separately. */
    fun <T : Any> create(slots: List<T?>, source: T, target: T, position: Int, marker: T): Plan<T>? {
        if (source == target || marker == source || marker == target || marker in slots ||
            position !in slots.indices || slots[position] != target || slots.count { it == source } != 1 ||
            slots.count { it == target } != 1) return null
        return Plan(slots.mapIndexed { index, item -> when { index == position -> marker; item == source -> null; else -> item } }, listOf(target, source))
    }

    fun <T : Any> add(slots: List<T?>, source: T, marker: T, position: Int): List<T?>? {
        if (source == marker || position !in slots.indices || slots[position] != marker || slots.count { it == source } != 1) return null
        return slots.map { if (it == source) null else it }
    }

    fun armed(since: Long, now: Long): Boolean = since >= 0 && now >= since && now - since >= HOVER_MS
}
