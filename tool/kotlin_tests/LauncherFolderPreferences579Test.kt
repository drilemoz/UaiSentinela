package alsistemas.uaisentinela.launcher

private data class Row(val key: String, val label: String)
fun main() {
    val p = LauncherFolderPreferencesPolicy
    val order = LauncherFolderPreferencesPolicy.Order.values()
    val rows = listOf(Row("b", "Beta"), Row("c", "Charlie"), Row("a", "Alpha"), Row("a2", "Alpha"))
    val usage = mapOf("a" to LauncherFolderPreferencesPolicy.Usage(5, 10), "b" to LauncherFolderPreferencesPolicy.Usage(2, 30), "a2" to LauncherFolderPreferencesPolicy.Usage(5, 20))
    fun sorted(o: LauncherFolderPreferencesPolicy.Order) = p.sorted(rows, o, { it.key }, { it.label }) { usage[it] ?: LauncherFolderPreferencesPolicy.Usage() }.map { it.key }
    val expected = listOf(listOf("a","a2","b","c"), listOf("c","b","a2","a"), listOf("a","a2","b","c"), listOf("b","a2","a","c"), listOf("b","c","a","a2"))
    var n = 0
    order.forEachIndexed { i, o -> check(sorted(o) == expected[i]); n++ }
    check(p.order(null,true) == LauncherFolderPreferencesPolicy.Order.MANUAL); n++
    check(p.order(null,false) == LauncherFolderPreferencesPolicy.Order.AZ); n++
    check(p.order("MANUAL",false) == LauncherFolderPreferencesPolicy.Order.AZ); n++
    check(p.order("BAD",true) == LauncherFolderPreferencesPolicy.Order.MANUAL); n++
    check(p.order("RECENT",false) == LauncherFolderPreferencesPolicy.Order.RECENT); n++
    check(p.next(LauncherFolderPreferencesPolicy.Usage(4,50), 40) == LauncherFolderPreferencesPolicy.Usage(5,50)); n++
    check(p.next(LauncherFolderPreferencesPolicy.Usage(Long.MAX_VALUE,50), 60) == LauncherFolderPreferencesPolicy.Usage(Long.MAX_VALUE,60)); n++
    check(p.popupHeightDp(1,3,800) == 122); n++
    check(p.popupHeightDp(3,3,800) == 122); n++
    check(p.popupHeightDp(4,3,800) == 244); n++
    check(p.popupHeightDp(24,3,800) <= 464); n++
    check(p.popupHeightDp(24,3,320) <= 186); n++
    check(p.popupHeightDp(0,0,0) == 80); n++
    check(rows.map { it.key } == listOf("b","c","a","a2")); n++
    check(p.sorted(emptyList<Row>(), order[0], { it.key }, { it.label }) { error("empty") }.isEmpty()); n++
    println("$n verificações de comportamento Kotlin/JVM aprovadas")
}
