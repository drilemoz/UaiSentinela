package alsistemas.uaisentinela.launcher

import android.graphics.Rect
import android.view.View

/** Reject new placements over visible occupied cells or external widgets. */
internal object LauncherClockPlacement {
    fun available(surface: View, clock: LauncherClockPolicy.Bounds, occupied: List<View>): Boolean {
        val origin = IntArray(2).also { surface.getLocationOnScreen(it) }
        val target = Rect(origin[0] + clock.left, origin[1] + clock.top,
            origin[0] + clock.left + clock.width, origin[1] + clock.top + clock.height)
        return occupied.none { view ->
            val visible = Rect()
            if (!view.isShown || !view.getLocalVisibleRect(visible)) false
            else {
                val location = IntArray(2).also { view.getLocationOnScreen(it) }
                visible.offset(location[0], location[1])
                Rect.intersects(target, visible)
            }
        }
    }
}
