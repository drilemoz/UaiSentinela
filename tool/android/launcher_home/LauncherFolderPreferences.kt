package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.content.Context

/** Local launcher preferences; folder identity is shared by HOME and drawer. No usage permission. */
internal class LauncherFolderPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("launcher_home", Context.MODE_PRIVATE)
    fun popup(id: String) = prefs.getBoolean("folder_popup:$id", false)
    fun order(id: String, manual: Boolean) = LauncherFolderPreferencesPolicy.order(prefs.getString("folder_order:$id", null), manual)
    fun forget(id: String) { prefs.edit().remove("folder_popup:$id").remove("folder_order:$id").apply() }
    fun foldersFirst() = prefs.getBoolean("drawer_folders_first", false)
    private fun usage(key: String) = LauncherFolderPreferencesPolicy.Usage(prefs.getLong("folder_use_count:$key", 0), prefs.getLong("folder_use_last:$key", 0))
    fun record(key: String) {
        val next = LauncherFolderPreferencesPolicy.next(usage(key), System.currentTimeMillis())
        prefs.edit().putLong("folder_use_count:$key", next.count).putLong("folder_use_last:$key", next.last).apply()
    }
    fun rows(folder: LauncherFolder, rows: List<LauncherAppNamesDialog.Item>) = LauncherFolderPreferencesPolicy.sorted(
        rows, order(folder.id, folder.id != LauncherDrawerFolderPolicy.SENTINELA_ID), { it.key }, { it.label }, ::usage)

    fun show(activity: Activity, design: LauncherDesign, folder: LauncherFolder, manage: (() -> Unit)?, reopen: () -> Unit) {
        val ui = LauncherSettingsUi(activity, design)
        val id = folder.id
        val manual = id != LauncherDrawerFolderPolicy.SENTINELA_ID
        val options = LauncherFolderPreferencesPolicy.Order.values().filter { manual || it != LauncherFolderPreferencesPolicy.Order.MANUAL }
        val actions = mutableListOf("Abertura: ${if (popup(id)) "Popup" else "Tela inteira"}", "Ordem: ${order(id, manual).label}")
        if (manage != null) actions.add("Organizar pasta")
        ui.choices("Preferências · ${folder.name}", actions, negative = "Voltar", onNegative = reopen) { index ->
            when (index) {
                0 -> ui.choices("Abertura", listOf("Tela inteira", "Popup"), negative = "Voltar", onNegative = { show(activity, design, folder, manage, reopen) }) {
                    prefs.edit().putBoolean("folder_popup:$id", it == 1).apply(); reopen()
                }
                1 -> ui.choices("Ordenação", options.map { it.label }, negative = "Voltar", onNegative = { show(activity, design, folder, manage, reopen) }) {
                    prefs.edit().putString("folder_order:$id", options[it].name).apply(); reopen()
                }
                2 -> manage?.invoke()
            }
        }
    }
    fun showDrawer(activity: Activity, design: LauncherDesign, refresh: () -> Unit) {
        val ui = LauncherSettingsUi(activity, design)
        val values = listOf("Misturadas em ordem alfabética", "Pastas antes dos aplicativos")
        ui.choices("Posição das pastas · ${values[if (foldersFirst()) 1 else 0]}", values) {
            prefs.edit().putBoolean("drawer_folders_first", it == 1).apply(); refresh()
        }
    }
}
