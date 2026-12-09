package alsistemas.uaisentinela.launcher

fun main() {
    val a = listOf("alpha", "module1", "beta", "module2", "gamma")
    val modules = setOf("module1", "module2", "hidden")
    val folders = listOf(LauncherFolder("user", "Ferramentas", listOf("alpha", "module1", "missing", "alpha")),
        LauncherFolder("second", "Outra", listOf("alpha", "beta")))
    val p = LauncherDrawerFolderPolicy.project(a, modules, folders)
    check(p.standalone == listOf("gamma"))
    check(p.groups.map { it.id } == listOf(LauncherDrawerFolderPolicy.SENTINELA_ID, "user", "second"))
    check(p.groups[0].keys == listOf("module1", "module2"))
    check(p.groups[1].keys == listOf("alpha"))
    check(p.groups[2].keys == listOf("beta"))
    check((p.standalone + p.groups.flatMap { it.keys }).sorted() == a.sorted())
    check(LauncherDrawerFolderPolicy.project(emptyList(), modules, folders).groups.isEmpty())
    check(LauncherDrawerFolderPolicy.project(listOf("module1"), modules, emptyList()).groups.single().keys == listOf("module1"))
    val controller = LauncherDrawerController<String>({it}, {it}, {it}, {it}, {0L})
    controller.replaceCatalog(a)
    val group: (List<String>) -> List<String> = { visible -> LauncherDrawerFolderPolicy.project(visible, modules, folders).let { it.standalone + it.groups.map { g -> g.name } } }
    val normal = controller.results("", emptySet(), false, true, 0, 2, group)
    check(normal.filtered.size == 4 && normal.page.size == 2)
    check(controller.results("module", emptySet(), false, false, 0, 20, group).filtered == listOf("module1", "module2"))
    check(controller.results("module", setOf("module1"), false, false, 0, 20, group).filtered == listOf("module2"))
    check(controller.results("", emptySet(), true, false, 0, 20, group).filtered == a)
    println("12 verificações de projeção/pesquisa/paginação aprovadas")
}
