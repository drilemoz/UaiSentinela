package alsistemas.uaisentinela.launcher

/** Compare extracted state transitions with the exact pre-extraction algorithm. */
fun main() {
    val tracker = LauncherSwipeTracker()
    var count = 0
    val values = listOf(-100f,-48f,-32f,-12f,0f,12f,32f,48f,100f,Float.NaN)
    for (x in values) for (y in values) for (elapsed in listOf(-1L,0L,179L,180L,181L,399L,400L,500L)) for (released in listOf(false,true)) {
        tracker.start = 0f to 0f; tracker.startedAt = 1000L
        var referenceStart: Pair<Float,Float>? = 0f to 0f
        if (released) referenceStart = null
        val expected = if (elapsed < 0 || elapsed >= 400L) {
            referenceStart = null; null
        } else {
            val threshold = LauncherGesturePolicy.swipeThreshold(48,32,8,elapsed)
            LauncherGesturePolicy.direction(x,y,threshold)?.also { referenceStart = null }
        }
        check(tracker.directionFor(x,y,1000L+elapsed,released,400L,48,32,8) == expected)
        check(tracker.start == referenceStart)
        count += 2
    }
    tracker.start = null
    check(tracker.directionFor(100f,0f,1001L,false,400L,48,32,8) == null); count++
    tracker.start = 0f to 0f; tracker.startedAt = 1000L
    check(tracker.directionFor(1f,1f,1010L,false,400L,48,32,8) == null); count++
    check(tracker.directionFor(0f,-80f,1020L,false,400L,48,32,8) == HomeDirection.UP); count++
    check(tracker.directionFor(0f,-80f,1030L,true,400L,48,32,8) == null); count++
    println("$count verificações de equivalência do gesto aprovadas")
}
