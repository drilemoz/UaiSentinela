package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherNamePolicy
    check(p.normalize(null) == null)
    check(p.normalize("") == null)
    check(p.normalize("  \n\t ") == null)
    check(p.normalize("  Cortana  ") == "Cortana")
    check(p.normalize("C\nortana") == "Cortana")
    check(p.normalize("a".repeat(45))?.length == 40)
    check(p.normalize("Configurações") == "Configurações")
    check(p.seed(emptyList(), false, listOf(1,2,1,3,4,5), 4) == listOf(1,2,3,4))
    check(p.seed(emptyList(), true, listOf(1,2), 4).isEmpty())
    check(p.seed(listOf(9), false, listOf(1,2), 4) == listOf(9))
    check(p.seed(listOf(9), true, listOf(1,2), 4) == listOf(9))
    check(p.seed(emptyList(), false, emptyList<Int>(), 4).isEmpty())
    check(p.seed(emptyList(), false, listOf(1), -1).isEmpty())
    check(LauncherCellPolicy.drop(listOf("a",null,"b"), "c", 1) == listOf("a","c","b"))
    check(LauncherCellPolicy.drop(listOf("a",null,"b"), "c", 0) == null)
    println("15 verificações Kotlin aprovadas")
}
