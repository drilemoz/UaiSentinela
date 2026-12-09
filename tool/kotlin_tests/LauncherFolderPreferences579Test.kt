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
    check(p.popupHeightDp(1,3,800) == 104); n++
    check(p.popupHeightDp(3,3,800) == 104); n++
    check(p.popupHeightDp(4,3,800) == 214); n++
    check(p.popupHeightDp(24,3,800) == 654); n++
    check(p.popupHeightDp(24,3,320) == 214); n++
    check(p.popupHeightDp(0,0,0) == 1); n++
    check(rows.map { it.key } == listOf("b","c","a","a2")); n++
    check(p.sorted(emptyList<Row>(), order[0], { it.key }, { it.label }) { error("empty") }.isEmpty()); n++
    check(p.popupHeightDp(19,4,800) == 544); n++
    check(p.popupHeightDp(19,4,650) == 544); n++
    check(p.popupHeightDp(19,4,580) == 434); n++
    check(p.popupHeightDp(19,4,580,125,6) == 387); n++
    check(p.popupHeightDp(19,4,130) == 34); n++
    for (height in 100..1000 step 17) {
        val actual = p.popupHeightDp(24,4,height,108,6)
        check(actual <= (height - 96).coerceAtLeast(1)); n++
        if (actual >= 108) { check((actual + 6) % 114 == 0); n++ }
    }
    println("$n verificações de comportamento Kotlin/JVM aprovadas")
}
