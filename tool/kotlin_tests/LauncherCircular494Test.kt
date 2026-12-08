package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherGridPolicy
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "Case ${checks + 1}" }; checks++ }
    for (count in 0..100) for (page in -1..count+1) for (delta in -2..2) for (loop in listOf(false,true)) {
        val n = count.coerceAtLeast(1)
        val current = page.coerceIn(0, n-1)
        val expected = if (loop) Math.floorMod(current + delta.coerceIn(-1,1), n) else (current + delta.coerceIn(-1,1)).coerceIn(0,n-1)
        verify(p.drawerStep(page,count,delta,loop) == expected)
    }
    for (enabled in listOf(false,true)) for (up in listOf(false,true)) for (down in listOf(false,true)) {
        val edge = p.verticalLoopEdge(enabled,up,down)
        verify(edge == if (!enabled || up == down) 0 else if (up) 1 else -1)
        for (direction in -1..1) for (count in listOf(0,1,2,102)) for (nowUp in listOf(false,true)) for (nowDown in listOf(false,true)) {
            val target = p.verticalLoopTarget(edge,direction,count,nowUp,nowDown)
            val expected = if (count >= 2 && edge != 0 && direction == edge && nowUp == up && nowDown == down) if (edge == 1) 0 else count-1 else null
            verify(target == expected)
        }
    }
    for (style in p.transitions + "bad") {
        verify(LauncherBackupPolicy.validScalar("launcher_appearance", "homeTransition", style) == (style in p.transitions))
        for (direction in -1..1) for (ready in listOf(false,true)) for (enabled in listOf(false,true)) {
            val plan = p.pageMotion(style,direction,ready,enabled)
            verify((plan != null) == (direction != 0 && ready && enabled && style in listOf("fade","slide","zoom")))
            if (plan != null) {
                verify(plan.offsetDp == if (style == "slide") direction*24 else 0)
                verify(plan.alpha in 0.55f..1f && plan.scale in 0.96f..1f && plan.durationMs in 150L..180L)
            }
        }
    }
    verify(LauncherBackupPolicy.validScalar("launcher_appearance","drawerLoop",true))
    verify(LauncherBackupPolicy.validScalar("launcher_appearance","drawerLoop",false))
    verify(!LauncherBackupPolicy.validScalar("launcher_appearance","drawerLoop","true"))
    verify(!LauncherBackupPolicy.allowed("launcher_home","drawerLoop"))
    verify(!LauncherBackupPolicy.allowed("launcher_home","homeTransition"))
    println("$checks verificações de rolagem circular, transição e backup aprovadas")
}
