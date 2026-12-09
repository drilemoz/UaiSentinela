package alsistemas.uaisentinela.launcher

import android.graphics.Rect
import android.view.View

/** Convert the root drag coordinates into one consistent screen coordinate system. */
internal class LauncherDropGeometry private constructor(private val x: Float, private val y: Float) {
    fun relativeTo(view: View): Pair<Float, Float> {
        val location = IntArray(2).also { view.getLocationOnScreen(it) }
        return (x - location[0]) to (y - location[1])
    }

    fun hits(view: View): Boolean {
        val bounds = Rect()
        if (!view.isShown || !view.getLocalVisibleRect(bounds)) return false
        val (localX, localY) = relativeTo(view)
        return LauncherDropPolicy.contains(localX, localY, bounds.left, bounds.top, bounds.right, bounds.bottom)
    }

    companion object {
        fun fromScreen(x: Float, y: Float) = LauncherDropGeometry(x, y)

        fun fromRoot(root: View, x: Float, y: Float): LauncherDropGeometry {
            val location = IntArray(2).also { root.getLocationOnScreen(it) }
            return LauncherDropGeometry(x + location[0], y + location[1])
        }
    }
}
