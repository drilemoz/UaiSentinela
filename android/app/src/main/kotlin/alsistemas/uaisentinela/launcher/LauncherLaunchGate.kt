package alsistemas.uaisentinela.launcher

/** Prevent reentrant dispatch and rapid repeats; a rejected dispatch never blocks a retry. */
internal class LauncherLaunchGate<T : Any>(private val duplicateWindowMs: Long = 600L) {
    private var inFlight = false
    private var last: T? = null
    private var lastAt: Long? = null
    fun begin(target: T, now: Long): Boolean {
        if (inFlight || (last == target && lastAt?.let { now >= it && now - it < duplicateWindowMs } == true)) return false
        inFlight = true
        return true
    }
    fun complete(target: T, now: Long, dispatched: Boolean) {
        inFlight = false
        if (dispatched) { last = target; lastAt = now }
        else { last = null; lastAt = null }
    }
    fun reset() { inFlight = false; last = null; lastAt = null }
}
