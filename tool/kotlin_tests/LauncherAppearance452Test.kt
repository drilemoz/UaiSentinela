package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherGridPolicy
    var cases = 0
    fun verify(ok: Boolean) { check(ok) { "case ${cases + 1}" }; cases++ }
    for (home in p.sizes) {
        verify(p.dockSize(0, home) == home.coerceAtMost(48))
        for (dock in p.sizes) verify(p.dockSize(dock, home) == dock)
        verify(p.dockSize(-1, home) == home.coerceAtMost(48))
    }
    for (gap in -1..15) {
        verify(p.spacing(gap, 4) == if (gap in p.gaps && gap > 0) gap else 4)
        verify(p.spacing(gap, 8) == if (gap in p.gaps && gap > 0) gap else 8)
        for (width in listOf(240,320,400,720)) {
            for (tile in listOf(48,60,76)) {
                val actualGap = p.spacing(gap, 4)
                val columns = p.columns(6,width,tile,actualGap)
                verify(columns in 1..6 && columns * tile + (columns-1)*actualGap <= width)
            }
        }
    }
    for (sp in 6..20) verify(p.option(sp,p.labelSizes,12) == if (sp in 10..16) sp else 12)
    verify(p.transitions == listOf("none","fade","slide","zoom"))
    val section = "launcher_appearance"
    for ((key, values) in mapOf("dockIconSize" to p.dockSizes, "homeGap" to p.gaps, "drawerGap" to p.gaps, "dockGap" to p.gaps, "homeLabelSize" to p.labelSizes, "drawerLabelSize" to p.labelSizes, "dockLabelSize" to p.labelSizes)) {
        for (v in values) verify(LauncherBackupPolicy.validScalar(section, key, v))
        verify(!LauncherBackupPolicy.validScalar(section, key, -99))
        verify(!LauncherBackupPolicy.validScalar(section, key, "12"))
    }
    for (v in p.transitions) verify(LauncherBackupPolicy.validScalar(section, "drawerTransition", v))
    verify(!LauncherBackupPolicy.validScalar(section, "drawerTransition", "unknown"))
    verify(LauncherBackupPolicy.validScalar(section, "iconSize", 44))
    verify(!LauncherBackupPolicy.allowed(section, "unrelated"))
    println("$cases verificações de aparência aprovadas")
}
