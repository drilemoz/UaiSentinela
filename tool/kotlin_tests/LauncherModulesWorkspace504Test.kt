package alsistemas.uaisentinela.launcher

fun main() {
    val pkg = "alsistemas.uaisentinela"
    val entries = LauncherModuleCatalog.entries
    val keys = entries.map { LauncherModuleCatalog.shortcutClass(pkg, it) }
    check(keys.distinct().size == 14)
    entries.zip(keys).forEach { (entry, key) ->
        check(LauncherModuleCatalog.resolveShortcut(pkg, pkg, key) == entry)
        check(LauncherModuleCatalog.resolveShortcut(pkg, "other.pkg", key) == null)
    }
    check(LauncherModuleCatalog.resolveShortcut(pkg, pkg, "$pkg.internal_module.unknown") == null)
    check(LauncherModuleCatalog.resolveShortcut(pkg, pkg, "$pkg.MainActivity") == null)
    val home = LauncherCellPolicy.drop(List<String?>(24) { null }, keys[0], 5)!!
    check(home[5] == keys[0])
    check(LauncherCellPolicy.restore(listOf(keys[0]), home, 24) == home)
    val moved = LauncherCellPolicy.drop(home, keys[0], 8)!!
    check(moved[5] == null && moved[8] == keys[0])
    val dock = LauncherOrder.place(listOf("external"), keys[0], null, 4)!!
    check(dock == listOf("external", keys[0]))
    check(LauncherOrder.place(keys.take(4), keys[4], null, 4) == null)
    val folder = LauncherFolderPolicy.create(emptyList(), "travel", "Viagens", keys[0])!!
    val added = LauncherFolderPolicy.add(folder, "travel", keys[1])!!
    check(added.single().members == keys.take(2))
    check(LauncherFolderPolicy.add(added, "travel", keys[1]) == added)
    check(LauncherFolderPolicy.remove(added, "travel", keys[0]).single().members == listOf(keys[1]))
    println("39 verificações Kotlin de identidade, organização e limites aprovadas")
}
