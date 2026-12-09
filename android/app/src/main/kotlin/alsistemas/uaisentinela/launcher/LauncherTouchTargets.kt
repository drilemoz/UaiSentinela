package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.view.View
import android.view.ViewGroup

internal object LauncherTouchTargets {
    fun overlay(point: LauncherDropGeometry, clock: View, empty: View?, widgets: ViewGroup?): Boolean {
        if (point.hits(clock) || (empty != null && point.hits(empty))) return true
        return widgets != null && (0 until widgets.childCount).any { point.hits(widgets.getChildAt(it)) }
    }

    fun dock(point: LauncherDropGeometry, row: ViewGroup,
             apps: Map<ComponentName, LauncherApp>): Pair<LauncherApp, View>? {
        for (i in 0 until row.childCount) {
            val tile = row.getChildAt(i)
            val component = tile.tag as? ComponentName ?: continue
            if (point.hits(tile)) return apps[component]?.let { it to tile }
        }
        return null
    }
}
