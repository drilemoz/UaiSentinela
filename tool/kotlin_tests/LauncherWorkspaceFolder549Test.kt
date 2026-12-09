package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherWorkspaceFolderPolicy
    val original = listOf("A", null, "B", "C", null)
    val plan = checkNotNull(p.create(original, "A", "B", 2, "F"))
    check(plan.slots == listOf(null, null, "F", "C", null))
    check(plan.members == listOf("B", "A"))
    check(original == listOf("A", null, "B", "C", null))
    check(p.create(original, "A", "A", 0, "F") == null)
    check(p.create(original, "A", "B", 3, "F") == null)
    check(p.create(original, "Z", "B", 2, "F") == null)
    check(p.create(original, "A", "B", 2, "C") == null)
    check(p.create(listOf("A", "A", "B"), "A", "B", 2, "F") == null)
    check(p.add(plan.slots, "C", "F", 2) == listOf(null, null, "F", null, null))
    check(p.add(plan.slots, "C", "F", 3) == null)
    check(p.add(plan.slots, "Z", "F", 2) == null)
    check(p.add(plan.slots, "F", "F", 2) == null)
    check(!p.armed(100, 549))
    check(p.armed(100, 550))
    check(!p.armed(-1, 1000))
    check(!p.armed(200, 199))
    check(p.nextName(emptyList()) == "Pasta")
    check(p.nextName(listOf(LauncherFolder("1", "pasta"), LauncherFolder("2", "Pasta 2"))) == "Pasta 3")
    check(p.token("abc") == "alsistemas.uaisentinela.folder/Folder_abc")
    check(LauncherFolderPolicy.add(listOf(LauncherFolder("f", "Pasta", (1..24).map(Int::toString))), "f", "25") == null)
    println("20 verificações de agrupamento aprovadas")
}
