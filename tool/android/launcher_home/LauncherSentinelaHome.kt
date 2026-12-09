package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.widget.GridView

/** Shared projection and one-time non-destructive HOME migration. No copied folder members. */
internal object LauncherSentinelaHome {
    fun folder(apps: Map<ComponentName, LauncherApp>, packageName: String, hidden: Set<String>,
               folders: List<LauncherFolder>): LauncherFolder {
        val visible = apps.values.filterNot { it.component.flattenToString() in hidden }
        return LauncherDrawerFolders.project(visible, packageName, folders)
            .firstOrNull { it.folder?.id == LauncherDrawerFolderPolicy.SENTINELA_ID }?.folder
            ?: LauncherFolder(LauncherDrawerFolderPolicy.SENTINELA_ID, "Sentinela", emptyList())
    }

    fun migrate(favorites: LauncherFavorites, folders: LauncherFolders, externalWidget: LauncherExternalWidget,
                apps: Map<ComponentName, LauncherApp>, desktop: Boolean, names: LauncherNames,
                grid: GridView, adapter: LauncherAppsAdapter, clockSurface: LauncherClockSurface, columns: Int): Boolean {
        val marker = folders.marker(LauncherDrawerFolderPolicy.SENTINELA_ID)
        val preferred = (0 until favorites.pageCount()).firstNotNullOfOrNull { page ->
            val slot = favorites.slots(page).indexOfFirst { component ->
                component != null && (apps[component]?.label?.contains("GitHub Manager", true) == true ||
                    component.packageName.contains("githubmanager", true))
            }
            if (slot < 0) null else LauncherDrawerFolderPolicy.Placement(page, slot)
        }
        val clockReserved = if (desktop && names.clockVisible()) {
            // If we are not viewing page zero, its free clock geometry is unknown.
            val allowed = if (favorites.page() == 0) (0 until grid.childCount).mapNotNull { i ->
                val tile = grid.getChildAt(i)
                val slot = adapter.logicalPosition(grid.firstVisiblePosition + i)
                if (slot >= 0 && tile.width > 0 && tile.height > 0 && LauncherClockPlacement.available(
                    clockSurface, clockSurface.clockBounds(names.clockConfig(), names.clockStyle().date != "hidden"), listOf(tile))) slot else null
            }.toSet() else emptySet()
            (0 until LauncherFavorites.MAX_FAVORITES).toSet() - allowed
        } else emptySet()
        val count = (favorites.pageCount() + 1).coerceAtMost(LauncherPagePolicy.MAX_PAGES)
        return favorites.installSentinelaFolder(marker, { page ->
            externalWidget.migrationReservedSlots(page, count) + if (page == 0) clockReserved else emptySet()
        }, preferred, columns)
    }
}
