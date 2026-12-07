package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherPagePolicy
    check(p.count(-1) == 1)
    check(p.count(99) == 5)
    check(p.selected(4, 2) == 1)
    check(p.selected(-1, 0) == 0)
    check(p.key(0) == "favorites")
    check(p.key(4) == "favorites_page_4")
    check(runCatching { p.key(5) }.isFailure)
    check(p.adjacent(0, 2, -1) == 0)
    check(p.adjacent(1, 2, 1) == 1)
    check(p.adjacent(1, 5, 99) == 2)
    check(p.canRemoveLast(2, true))
    check(!p.canRemoveLast(1, true))
    check(!p.canRemoveLast(2, false))
    val origin = listOf("a", "b")
    val dest = listOf("c")
    check(p.transfer(origin, dest, "a", 2, true) == (listOf("b") to listOf("c", "a")))
    check(p.transfer(origin, dest, "a", 2, false) == (origin to listOf("c", "a")))
    check(p.transfer(origin, dest, "x", 2, false) == (origin to listOf("c", "x")))
    check(p.transfer(origin, dest, "x", 2, true) == null)
    check(p.transfer(origin, dest, "c", 2, false) == null)
    check(p.transfer(origin, dest, "a", 1, true) == null)
    check(origin == listOf("a", "b") && dest == listOf("c"))
    println("20 verificações de páginas aprovadas")
}
