package alsistemas.uaisentinela.launcher

/** A drawer projection of visible catalog entries. Search and recents stay flat. */
internal object LauncherDrawerFolderPolicy {
    const val SENTINELA_ID = "drawer_builtin_sentinela"
    data class Group(val id: String, val name: String, val keys: List<String>)
    data class Projection(val standalone: List<String>, val groups: List<Group>)
    const val HOME_MIGRATION = "sentinela_home_v576"
    data class Placement(val page: Int, val slot: Int)

    /** Prefer the historical/GitHub neighbourhood, but never replace an occupied or reserved slot. */
    fun <T> placement(pages: List<List<T?>>, blocked: (Int) -> Set<Int>, preferred: Placement?, columns: Int): Placement? {
        val order = pages.indices.sortedBy { if (it == (preferred?.page ?: 0)) 0 else 1 + it }
        val c = columns.coerceAtLeast(1)
        for (page in order) {
            val anchor = if (page == preferred?.page) preferred.slot else 0
            val reserved = blocked(page)
            val free = pages[page].indices.filter { pages[page][it] == null && it !in reserved }
                .minWithOrNull(compareBy<Int> { kotlin.math.abs(it / c - anchor / c) + kotlin.math.abs(it % c - anchor % c) }.thenBy { it })
            if (free != null) return Placement(page, free)
        }
        return null
    }

    fun project(visible: List<String>, internal: Set<String>, folders: List<LauncherFolder>): Projection {
        val available = visible.toSet()
        val claimed = mutableSetOf<String>()
        val groups = mutableListOf<Group>()
        val sentinela = visible.filter { it in internal }.distinct()
        if (sentinela.isNotEmpty()) {
            groups.add(Group(SENTINELA_ID, "Sentinela", sentinela))
            claimed.addAll(sentinela)
        }
        folders.forEach { folder ->
            if (folder.id == SENTINELA_ID) return@forEach
            val keys = folder.members.distinct().filter { it in available && it !in claimed }
            if (keys.isNotEmpty()) {
                groups.add(Group(folder.id, folder.name, keys))
                claimed.addAll(keys)
            }
        }
        return Projection(visible.filterNot { it in claimed }, groups)
    }
}
