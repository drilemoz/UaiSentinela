package alsistemas.uaisentinela.launcher

fun main() {
    var checks = 0
    fun verify(condition: Boolean) { check(condition) { "case ${checks + 1}" }; checks++ }
    val p = LauncherGridPolicy
    for (style in p.transitions + listOf("", "bad")) {
        verify(LauncherBackupPolicy.validScalar("launcher_appearance", "drawerTransition", style) == (style in p.transitions))
        for (opening in listOf(false,true)) for (page in listOf(false,true))
            for (ready in listOf(false,true)) for (enabled in listOf(false,true)) {
                val plan = p.drawerMotion(style, opening, page, ready, enabled)
                val expected = ready && enabled && if (page) style == "fade" else style in listOf("fade","slide","zoom")
                verify((plan != null) == expected)
                if (plan != null) {
                    verify(plan.alpha in 0.55f..1f)
                    verify(plan.scale in 0.96f..1f)
                    verify(plan.durationMs in 150L..180L)
                    verify(plan.offsetDp == if (style == "slide") if (opening) 16 else -12 else 0)
                    verify((plan.scale < 1f) == (style == "zoom"))
                    verify((plan.durationMs == 150L) == (style == "fade"))
                }
            }
    }
    println("$checks verificações de movimento da gaveta aprovadas")
}
