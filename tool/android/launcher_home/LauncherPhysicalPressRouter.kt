package alsistemas.uaisentinela.launcher

import android.content.Context
import android.view.MotionEvent
import android.view.ViewConfiguration
import alsistemas.uaisentinela.launcher.LauncherInteractionHistory.Event as TraceEvent

/** Classifies owned physical touches; Activity supplies target resolution and UI effects. */
internal class LauncherPhysicalPressRouter<T : Any>(
    private val context: Context,
    private val iconGesture: LauncherIconGesture<T>,
    private val cancelHold: () -> Unit,
    private val refreshAppPress: (T, Float, Float) -> T?,
    private val trace: (TraceEvent) -> Unit,
    private val clearPress: () -> Unit,
    private val onTap: (T) -> Unit,
    private val onHold: (T) -> Unit,
) {
    fun route(event: MotionEvent, stationary: Boolean): Boolean {
        if (!iconGesture.ownsStream) return false
        val slop = LauncherGesturePolicy.iconSlop(ViewConfiguration.get(context).scaledTouchSlop.toFloat(), stationary)
        val candidate = iconGesture.holdTarget
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                iconGesture.move(event.rawX, event.rawY, slop)
                if (candidate != null && iconGesture.holdTarget == null) trace(TraceEvent.ICON_MOVED)
                if (iconGesture.holdTarget == null) cancelHold()
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_POINTER_UP -> {
                iconGesture.interrupt(); cancelHold()
            }
            MotionEvent.ACTION_UP -> {
                cancelHold()
                if (candidate != null) {
                    iconGesture.move(event.rawX, event.rawY, slop)
                    val current = if (iconGesture.wasMoved) null else refreshAppPress(candidate, event.rawX, event.rawY)
                    when (iconGesture.release(event.rawX, event.rawY, event.eventTime, slop,
                        ViewConfiguration.getLongPressTimeout().toLong(), current != null)) {
                        LauncherIconGesture.Release.TAP -> {
                            val resolved = requireNotNull(current)
                            clearPress()
                            onTap(resolved)
                            return true
                        }
                        LauncherIconGesture.Release.HOLD -> current?.let(onHold)
                        LauncherIconGesture.Release.REJECT -> return reject(TraceEvent.TAP_REJECTED_TARGET)
                        LauncherIconGesture.Release.SCROLL -> Unit
                    }
                } else if (iconGesture.wasInterrupted) {
                    return reject(TraceEvent.TAP_REJECTED_INTERRUPTED)
                }
            }
            MotionEvent.ACTION_CANCEL -> { cancelHold(); iconGesture.clear() }
        }
        return false
    }

    private fun reject(reason: TraceEvent): Boolean {
        clearPress()
        trace(reason)
        trace(TraceEvent.TAP_REJECTED)
        return true
    }
}
