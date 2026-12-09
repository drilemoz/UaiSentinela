package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.launcher.LauncherInteractionHistory.Event as TraceEvent
import alsistemas.uaisentinela.launcher.LauncherInteractionHistory.Surface as TraceSurface
import android.view.MotionEvent

/** Observes physical streams and owns their cleanup, without performing navigation. */
internal class LauncherTouchController {
    var surface: TraceSurface? = null
        private set
    val swipe = LauncherSwipeTracker()

    private fun trace(event: TraceEvent, surface: TraceSurface) = LauncherInteractionTrace.record(event, surface)

    fun finishTraceTouch(event: TraceEvent) {
        surface?.let { trace(event, it) }
        surface = null
    }

    fun observeInteraction(event: MotionEvent, surfaceAt: (LauncherDropGeometry) -> TraceSurface?,
        hasApp: (TraceSurface, Int, Int) -> Boolean) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                finishTraceTouch(TraceEvent.INTERRUPTED)
                val point = LauncherDropGeometry.fromScreen(event.rawX, event.rawY)
                val target = surfaceAt(point)
                surface = target
                if (target != null) trace(if (hasApp(target, event.rawX.toInt(), event.rawY.toInt()))
                    TraceEvent.DOWN_APP else TraceEvent.DOWN_OTHER, target)
            }
            MotionEvent.ACTION_UP -> surface?.let { trace(TraceEvent.UP, it) }
            MotionEvent.ACTION_CANCEL -> surface?.let { trace(TraceEvent.CANCEL, it) }
        }
    }

    fun dispatch(event: MotionEvent, route: (MotionEvent) -> Boolean, clearIcon: () -> Unit): Boolean =
        try { route(event) } finally {
            if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                clearIcon(); surface = null
            }
        }
}
