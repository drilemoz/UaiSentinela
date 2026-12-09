package alsistemas.uaisentinela.launcher

/** Single owner for a physical icon touch. No Android dependencies or retained views after clear. */
internal class LauncherIconGesture<T : Any> {
    enum class Release { TAP, HOLD, SCROLL, REJECT }
    private var target: T? = null
    private var x = 0f
    private var y = 0f
    private var started = 0L
    private var moved = false
    private var interrupted = false
    private var held = false
    val wasMoved: Boolean get() = moved
    val wasInterrupted: Boolean get() = interrupted
    val ownsStream: Boolean get() = target != null
    val holdTarget: T? get() = target?.takeUnless { moved || interrupted || held }

    fun begin(value: T, x: Float, y: Float, time: Long) {
        clear(); target = value; this.x = x; this.y = y; started = time
    }
    fun move(x: Float, y: Float, slop: Float) {
        if (ownsStream && LauncherGesturePolicy.movedBeyondSlop(x - this.x, y - this.y, slop)) moved = true
    }
    fun interrupt() { interrupted = true }
    fun markHeld() { held = true }
    fun release(x: Float, y: Float, time: Long, slop: Float, timeout: Long, valid: Boolean): Release {
        move(x, y, slop)
        if (!ownsStream || interrupted || time < started) return Release.REJECT
        if (held) return if (valid) Release.HOLD else Release.REJECT
        if (moved) return Release.SCROLL
        if (!valid) return Release.REJECT
        return if (time - started >= timeout) Release.HOLD else Release.TAP
    }
    fun clear() { target = null; moved = false; interrupted = false; held = false; started = 0L; x = 0f; y = 0f }
}
