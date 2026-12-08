package alsistemas.uaisentinela.launcher

fun main() {
    val entries = LauncherModuleCatalog.entries
    val index = LauncherDrawerPolicy.index(entries, { it.label }, {
        "Sentinela ${it.id} ${it.description} ${it.group.label}"
    })
    check(LauncherDrawerPolicy.filter(index, "sentinela").size == 15)
    check(LauncherDrawerPolicy.filter(index, "planejamento viagem").any { it.id == "trips" })
    check(LauncherDrawerPolicy.filter(index, "camera remota").single().id == "monitor")
    check(LauncherDrawerPolicy.filter(index, "energia").any { it.id == "energy" })
    check(LauncherDrawerPolicy.filter(index, "sincronizacao existente").single().id == "al_systems")
    check(LauncherDrawerPolicy.filter(index, "inexistente xyz").isEmpty())
    check((0..3).flatMap { LauncherDrawerPolicy.page(entries, it, 4) } == entries)
    println("7 verificações de pesquisa e paginação dos módulos aprovadas")
}
