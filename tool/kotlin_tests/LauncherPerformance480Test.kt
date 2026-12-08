package alsistemas.uaisentinela.launcher

fun main() {
    val source = (0..101).map { "Aplicativo $it" }
    val entries = LauncherDrawerPolicy.index(source, { it }, { "local" })
    val memo = LauncherDrawerPolicy.ResultCache<String>()
    var scans = 0
    fun search(query: String, catalog: List<LauncherDrawerPolicy.Entry<String>> = entries): List<String> =
        memo.get(catalog, query) { scans++; LauncherDrawerPolicy.filter(catalog, query) }
    var cases = 0
    val all = search(""); check(all == source); cases++
    for (size in listOf(1, 12, 24, 32, 100, 102, 200)) {
        for (page in 0..105) {
            val result = search("")
            check(LauncherDrawerPolicy.page(result, page, size) == source.drop(page * size).take(size)); cases++
        }
    }
    check(scans == 1); cases++
    check(search("APLICÁTIVO 1") == search("aplicativo 1")); check(scans == 2); cases++
    check(search("ausente").isEmpty()); check(scans == 3); cases++
    val changed = LauncherDrawerPolicy.index(listOf("Novo"), { it }, { "local" })
    check(search("ausente", changed).isEmpty()); check(scans == 4); cases++
    check(search("",changed) == listOf("Novo")); cases++
    memo.clear(); check(search("",changed) == listOf("Novo")); check(scans == 6); cases++
    for (budget in listOf(1, 1024, 1048576, 2097152, 4194304)) {
        check(LauncherMemoryPolicy.stoppedBudget(budget) in 1..budget); cases++
        if (budget >= 4) { check(LauncherMemoryPolicy.stoppedBudget(budget) == budget * 3 / 4); cases++ }
    }
    for (level in 0..100) {
        check(LauncherMemoryPolicy.evictOnPressure(level) == (level in 15..19 || level >= 40)); cases++
    }
    println("$cases verificações de desempenho aprovadas")
}
