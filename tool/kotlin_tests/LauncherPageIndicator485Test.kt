package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherPageIndicatorPolicy
    var cases = 0
    fun verify(ok: Boolean) { check(ok) { "Case ${cases + 1}" }; cases++ }
    for (count in -1..7) for (page in -2..8) for (desktop in listOf(false,true)) {
        val n = count.coerceIn(1,5)
        val index = page.coerceIn(0,n-1)
        val dots = List(n) { if (it == index) "●" else "○" }.joinToString(" ")
        val number = "${index+1}/$n"
        verify(p.text("default",desktop,page,count) == if (desktop) dots else "Página $number · $dots")
        verify(p.text("dots",desktop,page,count) == dots)
        verify(p.text("number",desktop,page,count) == number)
        verify(p.text("both",desktop,page,count) == "$number · $dots")
        verify(p.text("invalid",desktop,page,count) == p.text("default",desktop,page,count))
        for (organizing in listOf(false,true)) {
            verify(p.visible("auto",desktop,count,organizing) == (organizing || !desktop || n>1))
            verify(p.visible("always",desktop,count,organizing))
            verify(p.visible("hidden",desktop,count,organizing) == organizing)
        }
    }
    for (position in p.positions + "invalid") for (drawer in listOf(false,true)) verify(p.aboveGrid(position,drawer) == (!drawer && position=="top"))
    val keys = mapOf("pageIndicatorStyle" to p.styles,"pageIndicatorSize" to p.sizes,"pageIndicatorPosition" to p.positions,"pageIndicatorAlignment" to p.alignments,"pageIndicatorVisibility" to p.visibility)
    for ((key,values) in keys) {
        for (v in values) verify(LauncherBackupPolicy.validScalar("launcher_appearance",key,v))
        verify(!LauncherBackupPolicy.validScalar("launcher_appearance",key,"invalid"))
        verify(!LauncherBackupPolicy.validScalar("launcher_appearance",key,99))
        verify(!LauncherBackupPolicy.allowed("launcher_home",key))
    }
    val original = LauncherAppearance(drawerRows=8, homeRows=7, pageIndicatorStyle="both",pageIndicatorSize=20,pageIndicatorPosition="top",pageIndicatorAlignment="end",pageIndicatorVisibility="hidden")
    val restored = LauncherAppearanceScope.restore(original,LauncherAppearanceScope.Scope.HOME)
    verify(restored == LauncherAppearance(drawerRows=8))
    verify(LauncherAppearanceScope.restore(original,LauncherAppearanceScope.Scope.DRAWER) == original.copy(drawerRows=0))
    println("$cases verificações de indicador, backup e restauração aprovadas")
}
