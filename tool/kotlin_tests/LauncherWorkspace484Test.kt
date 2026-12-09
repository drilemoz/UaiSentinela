package alsistemas.uaisentinela.launcher
fun main() {
    val p = LauncherWorkspaceInteraction
    var n = 0
    fun verify(ok: Boolean) { check(ok) { "case ${n+1}" }; n++ }
    for (cols in 1..8) for (source in 0..23) {
        val slots = List(24) { if (it == source) "A" else if (it % 3 == 0) "B$it" else null }
        val targets = p.targets(slots, "A", cols)
        verify(targets.size == 23 && targets.none { it.slot == source })
        for (target in targets) {
            verify(target.rowFromBottom == target.slot / cols + 1 && target.column == target.slot % cols + 1)
            val next = LauncherCellPolicy.drop(slots, "A", target.slot)!!
            verify(next[target.slot] == "A" && next[source] == slots[target.slot] && next.filterNotNull().toSet() == slots.filterNotNull().toSet())
        }
        for (target in p.targets(slots,"NEW",cols)) {
            verify(slots[target.slot] == null)
            verify(LauncherCellPolicy.drop(slots,"NEW",target.slot)!!.filterNotNull().size == slots.filterNotNull().size + 1)
        }
    }
    val wait = LauncherWorkspaceInteraction.Press.WAIT; val menu = LauncherWorkspaceInteraction.Press.MENU
    val drag = LauncherWorkspaceInteraction.Press.DRAG; val cancel = LauncherWorkspaceInteraction.Press.CANCEL
    for (x in -15..15) for (y in -15..15) {
        val moved = x*x+y*y > 100
        verify(p.pressDecision(true,true,false,false,x.toFloat(),y.toFloat(),10f) == if (moved) drag else wait)
        verify(p.pressDecision(true,false,true,false,x.toFloat(),y.toFloat(),10f) == if (moved) cancel else menu)
        verify(p.pressDecision(true,true,false,true,x.toFloat(),y.toFloat(),10f) == cancel)
        verify(p.pressDecision(false,true,false,false,x.toFloat(),y.toFloat(),10f) == cancel)
    }
    verify(p.pressDecision(true,true,false,false,Float.NaN,0f,10f) == cancel)
    verify(p.pressDecision(true,false,true,false,0f,0f,Float.NaN) == cancel)
    verify(p.pressDecision(true,false,true,false,0f,0f,Float.POSITIVE_INFINITY) == cancel)
    verify(p.canUninstall("com.other","com.self",false))
    verify(!p.canUninstall("com.self","com.self",false))
    verify(!p.canUninstall("com.other","com.self",true))
    verify(!p.canUninstall("","com.self",false))
    println("$n verificações de posições, toque e desinstalação aprovadas")
}
