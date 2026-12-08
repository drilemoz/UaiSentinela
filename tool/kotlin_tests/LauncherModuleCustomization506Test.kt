package alsistemas.uaisentinela.launcher
fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "Case ${checks+1}" }; checks++ }
    val p = LauncherIconOverridePolicy
    for (individual in listOf(false,true)) for (pack in listOf("", "com.theme"))
        for (choice in listOf(null,"original","app:com.a/A","pack:com.theme:com.a/A","image:"+"a".repeat(64))) {
            verify(p.useLocalModuleIcon(individual,choice,pack) == (!individual || choice == "original" || (choice == null && pack.isEmpty())))
        }
    val pkg = "alsistemas.uaisentinela"
    for (entry in LauncherModuleCatalog.entries) {
        val cls = LauncherModuleCatalog.shortcutClass(pkg,entry)
        val component = "$pkg/$cls"
        verify(p.validKey(p.key(component)))
        verify(p.valid("app:$component"))
        verify(p.valid("pack:com.theme:$component"))
        verify(LauncherBackupPolicy.validScalar("launcher_names","name:$component","Meu módulo"))
        verify(LauncherBackupPolicy.validScalar("launcher_names",p.key(component),"original"))
        verify(LauncherModuleCatalog.resolveShortcut(pkg,pkg,cls)==entry)
        val indexed = LauncherDrawerPolicy.index(listOf(entry), { "Favorito" }, { "Sentinela ${it.id} ${it.label} ${it.description} ${it.group.label}" })
        verify(LauncherDrawerPolicy.filter(indexed,"favorito")==listOf(entry))
        verify(LauncherDrawerPolicy.filter(indexed,entry.label)==listOf(entry))
    }
    println("$checks verificações Kotlin/JVM aprovadas")
}
