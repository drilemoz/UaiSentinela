package alsistemas.uaisentinela.launcher

fun main() {
    var count = 0
    fun verify(ok: Boolean) { check(ok) { "Folder case ${count + 1}" }; count++ }
    val empty = emptyList<LauncherFolder>()
    val a = LauncherFolderPolicy.create(empty, "a", "  Trabalho  ", "one")!!
    verify(a.single() == LauncherFolder("a", "Trabalho", listOf("one")))
    verify(empty.isEmpty())
    verify(LauncherFolderPolicy.create(a, "b", "trabalho") == null)
    verify(LauncherFolderPolicy.create(a, "a", "Outra") == null)
    verify(LauncherFolderPolicy.create(a, "b", "  ") == null)
    verify(LauncherFolderPolicy.create(a, "b", "a".repeat(33)) == null)
    verify(LauncherFolderPolicy.validName("abc\u0000") == null)
    val b = LauncherFolderPolicy.create(a, "b", "Jogos")!!
    verify(b.size == 2 && b.last().members.isEmpty())
    verify(LauncherFolderPolicy.rename(b, "a", "JOGOS") == null)
    verify(LauncherFolderPolicy.rename(b, "missing", "Ok") == null)
    verify(LauncherFolderPolicy.rename(b, "a", "Estudo")!!.first() == a.first().copy(name = "Estudo"))
    val c = LauncherFolderPolicy.add(b, "b", "one")!!
    verify(c.first() == b.first() && c.last().members == listOf("one"))
    verify(LauncherFolderPolicy.add(c, "b", "one") == c)
    verify(LauncherFolderPolicy.add(c, "missing", "two") == null)
    verify(LauncherFolderPolicy.add(c, "b", "") == null)
    verify(LauncherFolderPolicy.remove(c, "a", "one").first().members.isEmpty())
    verify(LauncherFolderPolicy.remove(c, "a", "one").last() == c.last())
    verify(LauncherFolderPolicy.delete(c, "a") == listOf(c.last()))
    verify(LauncherFolderPolicy.move(c, "a", 1) == c.reversed())
    verify(LauncherFolderPolicy.move(c, "a", -1) == null)
    verify(LauncherFolderPolicy.move(c, "b", 0) == null)
    val full = (1..LauncherFolderPolicy.MAX_FOLDERS).map { LauncherFolder("$it", "Pasta $it") }
    verify(LauncherFolderPolicy.create(full, "extra", "Extra") == null)
    val fullMembers = listOf(LauncherFolder("a", "Pasta", (1..LauncherFolderPolicy.MAX_MEMBERS).map { "$it" }))
    verify(LauncherFolderPolicy.add(fullMembers, "a", "extra") == null)
    verify(LauncherFolderPolicy.add(fullMembers, "a", "1") == fullMembers)
    verify(c.first().members == listOf("one"))
    println("$count verificações LauncherFolderPolicy aprovadas")
}
