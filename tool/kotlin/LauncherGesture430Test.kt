package alsistemas.uaisentinela.launcher
fun main() {
    val p = LauncherGesturePolicy
    check(p.direction(0f,-50f,48f)==HomeDirection.UP)
    check(p.direction(0f,50f,48f)==HomeDirection.DOWN)
    check(p.direction(-50f,0f,48f)==HomeDirection.LEFT)
    check(p.direction(50f,0f,48f)==HomeDirection.RIGHT)
    check(p.direction(50f,50f,48f)==null)
    check(p.direction(10f,0f,48f)==null)
    check(p.direction(Float.NaN,50f,48f)==null)
    check(p.direction(50f,0f,0f)==null)
    check(p.decode(HomeDirection.UP,null)==HomeAction.DRAWER)
    check(p.decode(HomeDirection.DOWN,"invalid")==HomeAction.NONE)
    check(p.decode(HomeDirection.LEFT,"ENERGY")==HomeAction.ENERGY)
    check(p.decode(HomeDirection.RIGHT,null)==HomeAction.PREVIOUS)
    println("12 verificações Kotlin aprovadas")
}
