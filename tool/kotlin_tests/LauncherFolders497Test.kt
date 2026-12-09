package alsistemas.uaisentinela.launcher

fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "Folder check ${checks + 1}" }; checks++ }
    val other = LauncherFolder("other", "Outra", listOf("unchanged"))
    for (size in 0..24) {
        val members = (0 until size).map { "key$it" }
        val folder = LauncherFolder("f", "Pasta", members)
        val all = listOf(other, folder)
        verify(LauncherFolderPolicy.preview(members) == members.take(4))
        for (from in members.indices) for (to in -1..size) {
            val result = LauncherFolderPolicy.reorder(all, "f", members, members[from], to)
            if (to !in members.indices) verify(result == null) else {
                val expected = members.toMutableList().apply { add(to, removeAt(from)) }
                verify(result == listOf(other, folder.copy(members = expected)))
                verify(all.last().members == members)
                verify(result!!.last().members.toSet() == members.toSet())
            }
        }
        verify(LauncherFolderPolicy.reorder(all, "missing", members, "key0", 0) == null)
        verify(LauncherFolderPolicy.reorder(all, "f", members + "stale", "key0", 0) == null)
        verify(LauncherFolderPolicy.reorder(all, "f", members, "missing", 0) == null)
    }
    for (width in -20..1200) {
        val columns = LauncherFolderPolicy.columns(width)
        verify(columns in 2..4)
        verify(columns == (width.coerceAtLeast(0) / 88).coerceIn(2,4))
    }
    for (width in -20..1200) {
        verify(LauncherFolderPolicy.compactColumns(width) == (width.coerceAtLeast(0) / 80).coerceIn(2,4))
    }
    println("$checks verificações de pastas 497 aprovadas")
}
