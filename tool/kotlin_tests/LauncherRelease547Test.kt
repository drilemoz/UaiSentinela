package alsistemas.uaisentinela.launcher
fun main() {
    val g = LauncherIconGesture<String>()
    fun begin() = g.begin("app", 0f, 0f, 100L)
    fun release(x: Float, y: Float, valid: Boolean) = g.release(x,y,200L,12f,400L,valid)
    begin(); check(release(0f,-70f,false)==LauncherIconGesture.Release.SCROLL)
    begin(); check(release(0f,-2f,false)==LauncherIconGesture.Release.REJECT)
    begin(); check(release(0f,-2f,true)==LauncherIconGesture.Release.TAP)
    begin(); g.interrupt(); check(release(0f,-70f,true)==LauncherIconGesture.Release.REJECT)
    begin(); g.markHeld(); check(release(0f,-70f,false)==LauncherIconGesture.Release.REJECT)
    begin(); g.markHeld(); check(release(0f,-2f,true)==LauncherIconGesture.Release.HOLD)
    check(LauncherGesturePolicy.direction(0f,-70f,48f)==HomeDirection.UP)
    check(LauncherGesturePolicy.default(HomeDirection.UP)==HomeAction.DRAWER)
    println("8 verificações de soltura e gesto aprovadas")
}
