package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.content.ComponentName
import java.text.Collator

/** Bridge the shared folder store to the drawer without inserting virtual folder tokens into the app catalog. */
internal object LauncherDrawerFolders {
    fun project(visible: List<LauncherApp>, packageName: String, folders: List<LauncherFolder>, foldersFirst: Boolean = false): List<LauncherApp> {
        val byKey = visible.associateBy { it.component.flattenToString() }
        val internal = visible.filter { it.module != null || it.component.packageName == packageName }
            .map { it.component.flattenToString() }.toSet()
        val projection = LauncherDrawerFolderPolicy.project(byKey.keys.toList(), internal, folders)
        val rows = projection.standalone.mapNotNull(byKey::get) + projection.groups.map { group ->
            LauncherApp(ComponentName(LauncherWorkspaceFolderPolicy.PACKAGE,
                LauncherWorkspaceFolderPolicy.token(group.id).substringAfter('/')), group.name,
                folder = LauncherFolder(group.id, group.name, group.keys))
        }
        val collator = Collator.getInstance()
        return rows.sortedWith { a, b ->
            if (foldersFirst && (a.folder == null) != (b.folder == null)) { if (a.folder != null) -1 else 1 }
            else collator.compare(a.label, b.label)
        }
    }

    private fun compactLabel(app: LauncherApp): String = when (app.module?.id) {
        "settings" -> "Ajustes gerais"
        "backup" -> "Backup"
        "updates" -> "Atualizações"
        "trips" -> "Viagens"
        "energy" -> "Energia"
        "appearance" -> "Tema e cores"
        "diagnostics" -> "Diagnóstico"
        "health" -> "Saúde do sistema"
        else -> if (app.component.className == LauncherActivity::class.java.name) "Launcher" else app.label
    }

    fun open(activity: Activity, design: LauncherDesign, folder: LauncherFolder,
             apps: Map<ComponentName, LauncherApp>, opacity: Int,
             preferences: LauncherFolderPreferences, manage: (() -> Unit)?, reopen: () -> Unit, onLaunch: (LauncherApp) -> Unit, onActions: (LauncherApp) -> Unit) {
        val rows = folder.members.mapNotNull { key ->
            val component = ComponentName.unflattenFromString(key) ?: return@mapNotNull null
            val app = apps[component] ?: return@mapNotNull null
            LauncherAppNamesDialog.Item(key, if (folder.id == LauncherDrawerFolderPolicy.SENTINELA_ID) compactLabel(app) else app.label, component, accessibleLabel = app.label)
        }
        LauncherAppNamesDialog.showItems(activity, design, preferences.rows(folder, rows), folder.name,
            extraLabel = "Preferências", extraAction = { preferences.show(activity, design, folder, manage, reopen) },
            onLongPress = { row -> row.component?.let { apps[it] }?.let(onActions) },
            backgroundOpacity = opacity, folderGrid = true, expandedFolder = !preferences.popup(folder.id), folderSurface = true) { row ->
            row.component?.let { apps[it] }?.let(onLaunch)
        }
    }
}
