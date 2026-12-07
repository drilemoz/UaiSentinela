package alsistemas.uaisentinela.launcher

fun main() {
    var count = 0
    fun verify(ok: Boolean) { check(ok) { "Cross-area case ${count + 1}" }; count++ }
    val home = listOf("A", null, "B", null)
    val dock = listOf("D", "E")
    val initial = LauncherFolderPolicy.create(emptyList(), "one", "Trabalho", "A")!!
    verify(initial.single().members == listOf("A"))
    val copied = LauncherFolderPolicy.add(initial, "one", "D")!!
    verify(copied.single().members == listOf("A", "D"))
    verify(LauncherFolderPolicy.add(copied, "one", "D") == copied)
    verify(LauncherFolderPolicy.add(copied, "missing", "B") == null)
    verify(LauncherOrder.place(dock, "B", null, 4) == listOf("D", "E", "B"))
    verify(LauncherOrder.place(dock, "B", null, 2) == null)
    verify(LauncherCellPolicy.drop(home, "D", 1) == listOf("A", "D", "B", null))
    verify(LauncherCellPolicy.drop(home, "D", 0) == null)
    verify(LauncherCellPolicy.drop(home, "A", 2) == listOf("B", null, "A", null))
    verify(home == listOf("A", null, "B", null))
    verify(dock == listOf("D", "E"))
    verify(initial.single().members == listOf("A"))
    val full = listOf(LauncherFolder("one", "Trabalho", (1..24).map { "$it" }))
    verify(LauncherFolderPolicy.add(full, "one", "D") == null)
    verify(LauncherFolderPolicy.remove(copied, "one", "D") == initial)
    println("$count verificações de cópia entre áreas aprovadas")
}
