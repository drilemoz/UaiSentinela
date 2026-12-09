package alsistemas.uaisentinela.launcher

/** Independent shortcuts: editing a folder never changes favorites or the dock. */
internal data class LauncherFolder(val id: String, val name: String, val members: List<String> = emptyList())

internal object LauncherFolderPolicy {
    const val MAX_FOLDERS = 12
    const val MAX_MEMBERS = 24
    const val MAX_NAME = 32

    fun validName(value: String): String? = value.trim().takeIf {
        it.isNotEmpty() && it.length <= MAX_NAME && it.none { char -> char.isISOControl() }
    }

    fun create(folders: List<LauncherFolder>, id: String, name: String, member: String? = null): List<LauncherFolder>? {
        val clean = validName(name) ?: return null
        if (folders.size >= MAX_FOLDERS || id.isBlank() || folders.any { it.id == id || it.name.equals(clean, true) }) return null
        return folders + LauncherFolder(id, clean, listOfNotNull(member?.takeIf { it.isNotBlank() }))
    }

    fun rename(folders: List<LauncherFolder>, id: String, name: String): List<LauncherFolder>? {
        val clean = validName(name) ?: return null
        if (folders.none { it.id == id } || folders.any { it.id != id && it.name.equals(clean, true) }) return null
        return folders.map { if (it.id == id) it.copy(name = clean) else it }
    }

    fun add(folders: List<LauncherFolder>, id: String, member: String): List<LauncherFolder>? {
        val folder = folders.firstOrNull { it.id == id } ?: return null
        if (member.isBlank()) return null
        if (member in folder.members) return folders
        if (folder.members.size >= MAX_MEMBERS) return null
        return folders.map { if (it.id == id) it.copy(members = it.members + member) else it }
    }

    fun remove(folders: List<LauncherFolder>, id: String, member: String): List<LauncherFolder> =
        folders.map { if (it.id == id) it.copy(members = it.members.filterNot { key -> key == member }) else it }

    fun delete(folders: List<LauncherFolder>, id: String): List<LauncherFolder> = folders.filterNot { it.id == id }

    fun preview(members: List<String>): List<String> = members.take(4)

    fun columns(widthDp: Int): Int = (widthDp.coerceAtLeast(0) / 88).coerceIn(2, 4)

    /** Compact folder surface only; leave generic picker geometry unchanged. */
    fun compactColumns(widthDp: Int): Int = (widthDp.coerceAtLeast(0) / 80).coerceIn(2, 4)

    /** Reorder only this folder, rejecting a stale dialog snapshot. */
    fun reorder(folders: List<LauncherFolder>, id: String, expected: List<String>, member: String, position: Int): List<LauncherFolder>? {
        val folder = folders.firstOrNull { it.id == id } ?: return null
        if (folder.members != expected || position !in expected.indices) return null
        val from = expected.indexOf(member)
        if (from < 0) return null
        val next = expected.toMutableList().apply { add(position, removeAt(from)) }
        return folders.map { if (it.id == id) it.copy(members = next) else it }
    }

    fun move(folders: List<LauncherFolder>, id: String, offset: Int): List<LauncherFolder>? {
        val index = folders.indexOfFirst { it.id == id }
        if (index < 0 || offset !in listOf(-1, 1) || index + offset !in folders.indices) return null
        return folders.toMutableList().apply { add(index + offset, removeAt(index)) }
    }
}
