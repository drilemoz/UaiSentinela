package alsistemas.uaisentinela.launcher

import android.content.ClipData
import android.content.ComponentName
import android.view.View
import android.widget.GridView

/** Owns the local drag session, Android transport and visible workspace target resolution.
 * Navigation and persistence remain explicit decisions of the Activity. */
internal class LauncherDragController {
    enum class Area { FAVORITES, DOCK, DRAWER }
    data class LocalDrag(val component: ComponentName, val area: Area, val source: View,
        val directPage: Int? = null, var changed: Boolean = false)
    var current: LocalDrag? = null
    val folderHover = LauncherWorkspaceFolderHover()

    fun startTransport(drag: LocalDrag, tile: View, failure: (Throwable) -> Unit): Boolean =
        runCatching {
            drag.source.startDragAndDrop(ClipData.newPlainText("Uai Sentinela", ""), View.DragShadowBuilder(tile), drag, 0)
        }.onFailure(failure).getOrDefault(false)

    fun cancelTransport(drag: LocalDrag, failure: (Throwable) -> Unit) {
        runCatching { drag.source.cancelDragAndDrop() }.onFailure(failure)
    }

    /** Hit visible logical cells, accepting narrow gaps without guessing off-screen slots. */
    fun workspaceDropPosition(grid: GridView, adapter: LauncherAppsAdapter, x: Float, y: Float): Int {
        if (x < grid.paddingLeft || x >= grid.width - grid.paddingRight ||
            y < grid.paddingTop || y >= grid.height - grid.paddingBottom) return -1
        val exact = grid.pointToPosition(x.toInt(), y.toInt())
        if (exact != android.widget.AdapterView.INVALID_POSITION) return adapter.logicalPosition(exact)
        val bounds = (0 until grid.childCount).map { index ->
            val child = grid.getChildAt(index)
            LauncherCellPolicy.HitCell(grid.firstVisiblePosition + index,
                child.left, child.top, child.right, child.bottom)
        }
        return adapter.logicalPosition(LauncherCellPolicy.nearestCell(bounds, x, y, grid.horizontalSpacing, grid.verticalSpacing))
    }

    fun folderTarget(drag: LocalDrag, point: LauncherDropGeometry, grid: GridView,
        adapter: LauncherAppsAdapter, folders: LauncherFolders): LauncherWorkspaceFolderHover.Target? {
        for (index in 0 until grid.childCount) {
            val tile = grid.getChildAt(index) as? LauncherGridTile ?: continue
            val frame = tile.getChildAt(0)
            if (!point.hits(frame)) continue
            val position = grid.firstVisiblePosition + index
            val logical = adapter.logicalPosition(position)
            val folder = adapter.boundFolder(grid, tile, position)
            val component = folder?.let { folders.marker(it.id) }
                ?: LauncherGridHit.boundApp(grid, tile, adapter::getItem)?.component ?: return null
            if (component == drag.component) return null
            return LauncherWorkspaceFolderHover.Target(logical, component, folder?.id, tile)
        }
        return null
    }
}
