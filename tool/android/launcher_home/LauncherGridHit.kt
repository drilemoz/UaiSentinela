package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import android.view.View
import android.widget.GridView
import android.widget.LinearLayout

/** The component on the rendered tile is separate from its decoration tag. */
internal class LauncherGridTile(context: Context) : LinearLayout(context) {
    var boundPosition: Int = -1
    var boundComponent: ComponentName? = null
    var boundFolderId: String? = null
}

/** Match actual visible children and reject stale adapter bindings. */
internal object LauncherGridHit {
    fun boundApp(grid: GridView, tile: View, appAt: (Int) -> LauncherApp?): LauncherApp? {
        val index = grid.indexOfChild(tile)
        if (index < 0) return null
        return boundAppAt(grid, tile, grid.firstVisiblePosition + index, appAt)
    }

    /** The native callback supplies its adapter position; never substitute a neighbouring cell. */
    fun boundAppAt(grid: GridView, tile: View, position: Int, appAt: (Int) -> LauncherApp?): LauncherApp? {
        val boundTile = tile as? LauncherGridTile ?: return null
        val bound = boundTile.boundComponent ?: return null
        val index = position - grid.firstVisiblePosition
        if (position < 0 || index !in 0 until grid.childCount || grid.getChildAt(index) !== tile ||
            boundTile.boundPosition != position) return null
        return appAt(position)?.takeIf { it.component == bound }
    }

    fun find(grid: GridView, point: LauncherDropGeometry, appAt: (Int) -> LauncherApp?): Pair<LauncherApp, View>? {
        // Match the platform's touch hit test first: child visibility rectangles can be
        // clipped at the first/last visible row even while GridView accepts the touch.
        if (!point.hits(grid)) return null
        val (x, y) = point.relativeTo(grid)
        val position = grid.pointToPosition(kotlin.math.floor(x).toInt(), kotlin.math.floor(y).toInt())
        if (position >= 0) {
            val index = position - grid.firstVisiblePosition
            if (index !in 0 until grid.childCount) return null
            val tile = grid.getChildAt(index)
            // A native hit on a folder, empty or stale tile is NOT an app hit.
            return boundAppAt(grid, tile, position, appAt)?.let { it to tile }
        }
        // Retain the strict visible-child fallback for layout-specific hit regions.
        for (index in grid.childCount - 1 downTo 0) {
            val tile = grid.getChildAt(index)
            if (!point.hits(tile)) continue
            return boundApp(grid, tile, appAt)?.let { it to tile }
        }
        return null
    }
}
