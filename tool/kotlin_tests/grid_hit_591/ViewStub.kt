package android.view
import android.graphics.Rect
open class View {
    var isShown = true
    var screenX = 0
    var screenY = 0
    var visible = Rect(0, 0, 100, 100)
    fun getLocationOnScreen(out: IntArray) { out[0] = screenX; out[1] = screenY }
    fun getLocalVisibleRect(out: Rect): Boolean {
        out.left = visible.left; out.top = visible.top; out.right = visible.right; out.bottom = visible.bottom
        return out.right > out.left && out.bottom > out.top
    }
}
