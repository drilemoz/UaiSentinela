package alsistemas.uaisentinela.launcher

/** A drawer projection of visible catalog entries. Search and recents stay flat. */
internal object LauncherDrawerFolderPolicy {
    const val SENTINELA_ID = "drawer_builtin_sentinela"
    data class Group(val id: String, val name: String, val keys: List<String>)
    data class Projection(val standalone: List<String>, val groups: List<Group>)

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
