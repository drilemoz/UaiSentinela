package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import android.view.View
import android.widget.GridView
import android.widget.LinearLayout

/** The component on the rendered tile is separate from its decoration tag. */
internal class LauncherGridTile(context: Context) : LinearLayout(context) {
    var boundComponent: ComponentName? = null
    var boundFolderId: String? = null
}

/** Match actual visible children and reject stale adapter bindings. */
internal object LauncherGridHit {
    fun boundApp(grid: GridView, tile: View, appAt: (Int) -> LauncherApp?): LauncherApp? {
        val bound = (tile as? LauncherGridTile)?.boundComponent ?: return null
        val index = grid.indexOfChild(tile)
        if (index < 0) return null
        return appAt(grid.firstVisiblePosition + index)?.takeIf { it.component == bound }
    }

    fun find(grid: GridView, point: LauncherDropGeometry, appAt: (Int) -> LauncherApp?): Pair<LauncherApp, View>? {
        for (index in grid.childCount - 1 downTo 0) {
            val tile = grid.getChildAt(index)
            if (!point.hits(tile)) continue
            return boundApp(grid, tile, appAt)?.let { it to tile }
        }
        return null
    }
}
