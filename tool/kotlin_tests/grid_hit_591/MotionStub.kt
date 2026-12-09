package android.view
import android.content.Context
class MotionEvent(val actionMasked: Int, val rawX: Float, val rawY: Float, val eventTime: Long) {
    companion object {
        const val ACTION_DOWN = 0
        const val ACTION_UP = 1
        const val ACTION_MOVE = 2
        const val ACTION_CANCEL = 3
        const val ACTION_POINTER_DOWN = 5
        const val ACTION_POINTER_UP = 6
    }
}
class ViewConfiguration {
    val scaledTouchSlop = 8
    companion object {
        fun get(@Suppress("UNUSED_PARAMETER") context: Context) = ViewConfiguration()
        fun getLongPressTimeout() = 400
    }
}
