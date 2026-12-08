package alsistemas.uaisentinela.launcher
fun main() {
    val p = LauncherGesturePolicy
    var n = 0
    fun verify(ok: Boolean) { check(ok) { "case ${n+1}" }; n++ }
    for (density in 1..4) for (slop in 1..30) for (elapsed in listOf(-1L,0L,1L,100L,180L,181L,499L,500L)) {
        val threshold = p.swipeThreshold(48*density,32*density,slop,elapsed)
        verify(threshold == maxOf((if (elapsed in 0..180) 32*density else 48*density).toFloat(),3f*slop))
        verify(p.direction(threshold,0f,threshold) == HomeDirection.RIGHT)
        verify(p.direction(-threshold,0f,threshold) == HomeDirection.LEFT)
        verify(p.direction(0f,threshold,threshold) == HomeDirection.DOWN)
        verify(p.direction(0f,-threshold,threshold) == HomeDirection.UP)
        verify(p.direction(threshold,threshold,threshold) == null)
        verify(p.direction(threshold-0.1f,0f,threshold) == null)
    }
    for (slop in 1..12) for (x in -12..12) for (y in -12..12) {
        verify(p.movedBeyondSlop(x.toFloat(),y.toFloat(),slop.toFloat()) == (x*x+y*y > slop*slop))
    }
    verify(p.movedBeyondSlop(Float.NaN,0f,8f)); verify(p.movedBeyondSlop(0f,0f,Float.NaN))
    verify(p.direction(Float.NaN,0f,32f)==null)
    verify(p.swipeThreshold(0,0,0,0L)==3f)
    println("$n verificações de gestos aprovadas")
}
