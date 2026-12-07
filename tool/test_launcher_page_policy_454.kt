package alsistemas.uaisentinela.launcher

// Standalone JVM test: compile together with LauncherPagePolicy.kt.
fun main() {
    val p = LauncherPagePolicy
    check(p.moveOrder(5, 1, 3) == listOf(0, 2, 3, 1, 4))
    check(p.moveOrder(5, 4, 1) == listOf(0, 4, 1, 2, 3))
    check(p.moveOrder(5, 0, 2) == null)
    check(p.moveOrder(5, 2, 0) == null)
    check(p.moveOrder(5, 2, 2) == null)
    check(p.removeOrder(5, 2) == listOf(0, 1, 3, 4))
    check(p.removeOrder(1, 0) == null)
    check(p.removeOrder(5, 0) == null)
    check(!p.canRemove(2, 5, false))
    check(p.canRemove(2, 5, true))
    check(p.remapSelection(listOf(0, 2, 3, 1, 4), 1) == 3)
    check(p.remapSelection(listOf(0, 1, 3, 4), 3) == 2)
    check(p.remapSelection(listOf(0, 1, 2), 3) == 2)
    check(p.remapSelection(listOf(0, 2, 3), 1) == 1)
    check(p.step(0, 5, -1, true) == 4)
    check(p.step(4, 5, 1, true) == 0)
    check(p.step(0, 5, -1, false) == 0)
    check(p.step(4, 5, 1, false) == 4)
    check(p.step(0, 1, 1, true) == 0)
    println("19 verificações Kotlin de política de páginas aprovadas")
}
