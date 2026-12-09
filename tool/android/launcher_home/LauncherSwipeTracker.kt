package alsistemas.uaisentinela.launcher

/** Coordinates and time for a single HOME/drawer swipe; no Android dependencies. */
internal class LauncherSwipeTracker {
    var start: Pair<Float, Float>? = null
    var startedAt = 0L

    fun directionFor(x: Float, y: Float, time: Long, released: Boolean, timeout: Long,
        normalPx: Int, fastPx: Int, slop: Int): HomeDirection? {
        val origin = start ?: return null
        val elapsed = time - startedAt
        if (released) start = null
        if (elapsed < 0 || elapsed >= timeout) {
            start = null
            return null
        }
        val threshold = LauncherGesturePolicy.swipeThreshold(normalPx, fastPx, slop, elapsed)
        return LauncherGesturePolicy.direction(x - origin.first, y - origin.second, threshold)
            ?.also { start = null }
    }
}
