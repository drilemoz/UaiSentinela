package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName

/** Dialog only; name persistence and catalog refresh remain with the caller. */
internal object LauncherShortcutEditor {
    fun show(activity: Activity, design: LauncherDesign, app: LauncherApp,
             organization: List<Pair<String, () -> Unit>>?,
             available: (ComponentName) -> Boolean, saveName: (ComponentName, String?) -> Unit,
             customizeIcon: (LauncherApp) -> Unit, filterApps: () -> Unit) {
        if (!available(app.component)) return
        val ui = LauncherSettingsUi(activity, design)
        val input = ui.textField("Nome do atalho").apply {
            setText(app.label); selectAll()
            filters = arrayOf(android.text.InputFilter.LengthFilter(LauncherNamePolicy.MAX_LENGTH))
        }
        fun save(value: String?) {
            if (!available(app.component)) return
            saveName(app.component, value)
        }
        val form = ui.column().apply {
            setPadding(ui.dp(16), ui.dp(8), ui.dp(16), ui.dp(12)); ui.append(this, input, gapDp = 8)
        }
        val dialog = AlertDialog.Builder(ui.context)
            .setTitle(if (organization == null) "Nome do atalho" else "Editar atalho").setView(android.widget.ScrollView(ui.context).apply { addView(form) })
            .setMessage(if (organization == null) "Altera apenas o nome exibido no launcher." else "O ícone é aplicado pelo seletor; salve o nome separadamente.")
            .setPositiveButton("Salvar") { _, _ -> save(input.text.toString()) }
            .setNeutralButton("Restaurar") { _, _ -> save(null) }
            .setNegativeButton("Cancelar", null).create()
        if (organization != null) {
            ui.append(form, ui.button("Personalizar ícone") { customizeIcon(app) }, gapDp = 8)
            if (organization.isNotEmpty()) ui.append(form, ui.button("Organização do atalho") {
                ui.choices("Organização do atalho", organization.map { it.first }) { index ->
                    dialog.dismiss()
                    if (available(app.component)) { organization[index].second(); filterApps() }
                }
            }, gapDp = 8)
        }
        dialog.show(); ui.style(dialog)
    }
}
