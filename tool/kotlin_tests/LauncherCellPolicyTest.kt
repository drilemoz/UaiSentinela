package alsistemas.uaisentinela.launcher

fun main() {
    var checks = 0
    fun verify(condition: Boolean) { check(condition); checks++ }
    val initial = LauncherCellPolicy.restore(listOf("A", "B"), emptyList(), 4)
    verify(initial == listOf("A", "B", null, null))
    val moved = LauncherCellPolicy.drop(initial, "A", 3)!!
    verify(moved == listOf(null, "B", null, "A"))
    verify(LauncherCellPolicy.restore(listOf("B", "A"), moved, 4) == moved)
    verify(LauncherCellPolicy.drop(moved, "A", 1) == listOf(null, "A", null, "B"))
    verify(LauncherCellPolicy.drop(moved, "C", 1) == null)
    verify(LauncherCellPolicy.drop(moved, "C", 0) == listOf("C", "B", null, "A"))
    verify(LauncherCellPolicy.drop(moved, "A", -1) == null)
    verify(LauncherCellPolicy.drop(moved, "A", 4) == null)
    verify(LauncherCellPolicy.drop(moved, "A", 3) == moved)
    verify(LauncherCellPolicy.restore(listOf("A"), moved, 4) == listOf(null, null, null, "A"))
    verify(LauncherCellPolicy.restore(listOf("B", "A", "C"), moved, 4) == listOf("C", "B", null, "A"))
    verify(LauncherCellPolicy.restore(listOf("A", "B"), listOf("X", "A", "A", null), 4) == listOf("B", "A", null, null))
    verify(LauncherCellPolicy.restore(listOf("A", "A", "B"), emptyList(), 2) == listOf("A", "B"))
    verify(LauncherCellPolicy.reorder(moved, listOf("A", "B"), 4) == listOf(null, "A", null, "B"))
    verify(LauncherCellPolicy.restore((1..30).toList(), emptyList(), 24).size == 24)
    verify(LauncherCellPolicy.drop(listOf("A", "B"), "C", 0) == null)
    verify(LauncherCellPolicy.restore(emptyList<String>(), moved, 4).all { it == null })
    verify(initial == listOf("A", "B", null, null))
    println("$checks verificações de células aprovadas")
}
