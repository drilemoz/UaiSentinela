package alsistemas.uaisentinela.launcher

fun main() {
    val policy = LauncherWorkspacePolicy
    check(policy.remaining(0, 24) == 24)
    check(policy.remaining(24, 24) == 0)
    check(policy.remaining(25, 24) == 0)
    check(policy.remaining(20, 24) == 4)
    check(policy.remaining(-1, 24) == 24)
    check(policy.remaining(1, -1) == 0)
    check(policy.additions(listOf("a"), listOf("b", "a", "b", "c"), setOf("a", "b", "c"), 3) == listOf("b", "c"))
    check(policy.additions(listOf("a"), listOf("x", "b"), setOf("a", "b"), 2) == listOf("b"))
    check(policy.additions(listOf("a"), listOf("b", "c"), setOf("b", "c"), 2) == listOf("b"))
    check(policy.additions(listOf("a"), listOf("b"), setOf("b"), 1).isEmpty())
    check(policy.additions(emptyList<String>(), listOf("b"), emptySet(), 24).isEmpty())
    check(policy.additions(emptyList<String>(), emptyList(), setOf("b"), 24).isEmpty())
    println("12 checks passed")
}
