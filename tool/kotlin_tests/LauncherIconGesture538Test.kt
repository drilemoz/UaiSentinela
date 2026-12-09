package alsistemas.uaisentinela.launcher

fun main() {
    val g = LauncherIconGesture<String>()
    val tap = LauncherIconGesture.Release.TAP
    val hold = LauncherIconGesture.Release.HOLD
    val scroll = LauncherIconGesture.Release.SCROLL
    val reject = LauncherIconGesture.Release.REJECT
    fun begin() = g.begin("app", 10f, 10f, 100L)
    fun release(x: Float = 10f, y: Float = 10f, time: Long = 215L, valid: Boolean = true) =
        g.release(x,y,time,8f,400L,valid)
    begin(); check(g.ownsStream); check(g.holdTarget == "app"); check(release() == tap)
    begin(); g.move(14f,14f,8f); check(release(14f,14f) == tap)
    begin(); check(release(time=500L) == hold)
    begin(); g.markHeld(); check(g.holdTarget == null); check(release() == hold)
    begin(); g.move(40f,10f,8f); g.move(10f,10f,8f); check(g.holdTarget == null); check(release() == scroll)
    begin(); check(release(30f,10f) == scroll)
    begin(); check(release(valid=false) == reject)
    begin(); g.interrupt(); check(g.wasInterrupted); check(release() == reject)
    begin(); check(release(time=99L) == reject)
    begin(); g.clear(); check(!g.ownsStream); check(release() == reject)
    begin(); g.move(Float.NaN,10f,8f); check(g.holdTarget == null)
    val gate = LauncherLaunchGate<String>()
    check(gate.begin("a",100L)); check(!gate.begin("b",101L)); gate.complete("a",110L,true)
    check(!gate.begin("a",709L)); check(gate.begin("a",710L)); gate.complete("a",711L,false)
    check(gate.begin("a",712L)); gate.complete("a",713L,true)
    check(gate.begin("b",714L)); gate.complete("b",715L,true)
    gate.reset(); check(gate.begin("b",716L)); gate.complete("b",717L,false)
    check(gate.begin("b",718L)); gate.complete("b",719L,true)
    println("25 verificações de gestos e abertura aprovadas")
}
