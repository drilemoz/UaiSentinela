package alsistemas.uaisentinela.launcher

import android.content.Context
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.GridView
import alsistemas.uaisentinela.AppDiagnostics
import alsistemas.uaisentinela.launcher.LauncherInteractionHistory.Event as TraceEvent

/** Routes recognized workspace swipes; null leaves the touch stream to its owner. */
internal class LauncherSwipeRouter(
    private val context: Context,
    private val touchController: LauncherTouchController,
    private val dp: (Int) -> Int,
    private val grid: () -> GridView,
    private val itemCount: () -> Int,
    private val horizontalDrawer: () -> Boolean,
    private val dispatchNative: (MotionEvent) -> Boolean,
    private val trace: (TraceEvent) -> Unit,
    private val clearAppPress: () -> Unit,
    private val performAction: (HomeAction) -> Unit,
) {
    var verticalLoopEdge = 0
    var gestureConsumed = false

    fun route(event: MotionEvent, drawer: Boolean, organizing: Boolean, dragging: Boolean): Boolean? {
        if (gestureConsumed) {
            if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) trace(TraceEvent.CONSUMED)
            if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) gestureConsumed = false
            return true
        }
        if (event.actionMasked == MotionEvent.ACTION_POINTER_DOWN || event.actionMasked == MotionEvent.ACTION_CANCEL ||
            (drawer && !horizontalDrawer() && verticalLoopEdge == 0) || organizing || dragging) touchController.swipe.start = null
        if (event.actionMasked == MotionEvent.ACTION_MOVE || event.actionMasked == MotionEvent.ACTION_UP) {
            val direction = touchController.swipe.directionFor(event.rawX, event.rawY, event.eventTime,
                event.actionMasked == MotionEvent.ACTION_UP, ViewConfiguration.getLongPressTimeout().toLong(),
                dp(48), dp(32), ViewConfiguration.get(context).scaledTouchSlop)
            if (direction != null) {
                if (drawer && !horizontalDrawer()) {
                    val delta = when (direction) {
                        HomeDirection.UP -> 1
                        HomeDirection.DOWN -> -1
                        else -> 0
                    }
                    val target = LauncherGridPolicy.verticalLoopTarget(verticalLoopEdge, delta, itemCount(),
                        grid().canScrollVertically(-1), grid().canScrollVertically(1))
                    verticalLoopEdge = 0
                    if (target != null) {
                        trace(TraceEvent.SWIPE)
                        clearAppPress()
                        val cancel = MotionEvent.obtain(event)
                        cancel.action = MotionEvent.ACTION_CANCEL
                        try { dispatchNative(cancel) } finally { cancel.recycle() }
                        grid().setSelection(target)
                        if (event.actionMasked != MotionEvent.ACTION_UP) gestureConsumed = true
                        return true
                    }
                    return dispatchNative(event)
                }
                val action = if (horizontalDrawer()) when (direction) {
                    HomeDirection.LEFT -> HomeAction.NEXT
                    HomeDirection.RIGHT -> HomeAction.PREVIOUS
                    else -> HomeAction.NONE
                } else LauncherGestureSettings.action(context, direction)
                val scroll = when (direction) {
                    HomeDirection.UP -> grid().canScrollVertically(1)
                    HomeDirection.DOWN -> grid().canScrollVertically(-1)
                    else -> false
                }
                if (!scroll && action != HomeAction.NONE) {
                    trace(TraceEvent.SWIPE)
                    clearAppPress()
                    val cancel = MotionEvent.obtain(event)
                    cancel.action = MotionEvent.ACTION_CANCEL
                    try { dispatchNative(cancel) } finally { cancel.recycle() }
                    if (event.actionMasked != MotionEvent.ACTION_UP) gestureConsumed = true
                    AppDiagnostics.launcherStage("gesture")
                    performAction(action)
                    return true
                }
            }
        }
        return null
    }
}
