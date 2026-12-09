package alsistemas.uaisentinela.launcher

import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration

/** Dedicated page and drawer handle listeners; does not own the grid touch stream. */
internal class LauncherSurfaceGestures(private val context: Context, private val dp: (Int) -> Int) {
    fun installPageGesture(view: View, stepPage: (Int) -> Unit) {
        var startX = 0f
        var startY = 0f
        var tracking = false
        val slop = ViewConfiguration.get(context).scaledTouchSlop
        val threshold = maxOf(dp(40), slop * 3)
        view.setOnTouchListener { target, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX; startY = event.rawY; tracking = true
                    target.isPressed = true
                    target.parent?.requestDisallowInterceptTouchEvent(true)
                }
                MotionEvent.ACTION_POINTER_DOWN -> { tracking = false; target.isPressed = false }
                MotionEvent.ACTION_MOVE -> {
                    if (kotlin.math.abs(event.rawX - startX) > slop || kotlin.math.abs(event.rawY - startY) > slop) target.isPressed = false
                }
                MotionEvent.ACTION_UP -> {
                    val dx = event.rawX - startX
                    val dy = event.rawY - startY
                    target.isPressed = false
                    if (tracking) {
                        if (kotlin.math.abs(dx) >= threshold && kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.5f) stepPage(if (dx < 0) 1 else -1)
                        else if (kotlin.math.abs(dx) <= slop && kotlin.math.abs(dy) <= slop) target.performClick()
                    }
                    tracking = false
                    target.parent?.requestDisallowInterceptTouchEvent(false)
                }
                MotionEvent.ACTION_CANCEL -> {
                    tracking = false; target.isPressed = false
                    target.parent?.requestDisallowInterceptTouchEvent(false)
                }
            }
            true
        }
    }

    fun installDrawerGesture(view: View, drawer: () -> Boolean, showDrawer: (Boolean) -> Unit) {
        var startX = 0f
        var startY = 0f
        var startedAt = 0L
        var tracking = false
        var moved = false
        val slop = ViewConfiguration.get(context).scaledTouchSlop
        view.setOnTouchListener { target, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX; startY = event.rawY; startedAt = event.eventTime
                    tracking = true; moved = false
                    target.isPressed = true
                    target.parent?.requestDisallowInterceptTouchEvent(true)
                    true
                }
                MotionEvent.ACTION_POINTER_DOWN -> { tracking = false; target.isPressed = false; true }
                MotionEvent.ACTION_MOVE -> {
                    moved = moved || LauncherGesturePolicy.movedBeyondSlop(event.rawX-startX, event.rawY-startY, slop.toFloat())
                    if (moved) target.isPressed = false
                    true
                }
                MotionEvent.ACTION_UP -> {
                    target.isPressed = false
                    val dx = event.rawX - startX
                    val dy = event.rawY - startY
                    val elapsed = event.eventTime - startedAt
                    val threshold = LauncherGesturePolicy.swipeThreshold(dp(48), dp(32), slop, elapsed)
                    if (tracking) {
                        when (LauncherGesturePolicy.direction(dx, dy, threshold)) {
                            HomeDirection.UP -> if (!drawer()) showDrawer(true)
                            HomeDirection.DOWN -> if (drawer()) showDrawer(false)
                            else -> if (!moved && !LauncherGesturePolicy.movedBeyondSlop(dx, dy, slop.toFloat())) target.performClick()
                        }
                    }
                    tracking = false
                    target.parent?.requestDisallowInterceptTouchEvent(false)
                    true
                }
                MotionEvent.ACTION_CANCEL -> { tracking = false; target.isPressed = false; target.parent?.requestDisallowInterceptTouchEvent(false); true }
                else -> true
            }
        }
    }
}
