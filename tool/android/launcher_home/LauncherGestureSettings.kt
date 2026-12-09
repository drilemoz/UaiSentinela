package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.widget.LinearLayout
import android.widget.ScrollView

internal object LauncherGestureSettings {
    const val FILE = "launcher_gestures"
    fun action(context: Context, direction: HomeDirection): HomeAction = LauncherGesturePolicy.decode(direction,
        runCatching { context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(direction.name, null) }.getOrNull())

    fun show(activity: Activity, desktop: Boolean) {
        if (activity.isFinishing || activity.isDestroyed) return
        val ui = LauncherSettingsUi(activity, LauncherDesign.read(activity))
        val prefs = activity.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val draft = HomeDirection.values().associateWith { action(activity, it) }.toMutableMap()
        val form = ui.column().apply { setPadding(ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8), ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8)) }
        val status = ui.status(if (desktop) "Ativos na grade da área de trabalho." else
            "Ative a área de trabalho limpa em Tela inicial para usar estes gestos.", positive = desktop)
        ui.append(form, status)
        val controls = ui.column()
        val count = ui.label("", 13f, true)
        form.addView(ui.heading("Deslizar um dedo"))
        ui.append(form, count)
        form.addView(controls)
        fun render() {
            controls.removeAllViews()
            count.text = "${draft.values.count { it != HomeAction.NONE }} de ${HomeDirection.values().size} gestos ativos"
            HomeDirection.values().forEach { direction ->
                ui.append(controls, ui.navigationRow(direction.symbol, direction.label, draft.getValue(direction).label) {
                    val options = HomeAction.values()
                    val choices = ui.column().apply { setPadding(ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(6), ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(6)) }
                    val group = android.widget.RadioGroup(ui.context).apply { orientation = LinearLayout.VERTICAL }
                    options.forEachIndexed { index, option ->
                        group.addView(ui.radio(option.label, index + 1), android.widget.RadioGroup.LayoutParams(-1, -2))
                    }
                    group.check(options.indexOf(draft.getValue(direction)) + 1)
                    choices.addView(group)
                    val picker = AlertDialog.Builder(ui.context).setTitle(direction.label)
                        .setView(ScrollView(ui.context).apply { addView(choices) })
                        .setPositiveButton("Escolher") { _, _ ->
                            options.getOrNull(group.checkedRadioButtonId - 1)?.let { draft[direction] = it }
                            render()
                        }.setNegativeButton("Cancelar", null).create()
                    picker.show(); ui.style(picker)
                })
            }
        }
        render()
        form.addView(ui.heading("Comportamento"))
        ui.append(form, ui.helpRow("Onde os gestos funcionam", "Área de trabalho, rolagem e acessibilidade") {
            ui.help("Gestos da área de trabalho", "Deslize um dedo sobre a grade da área de trabalho limpa, inclusive começando sobre um ícone antes de segurá-lo. A rolagem vertical tem prioridade quando há conteúdo para rolar. Os gestos não são reconhecidos durante organização, arraste, toque prolongado ou exploração por toque. A gaveta horizontal mantém sua própria navegação entre páginas; o botão da gaveta mantém seu comportamento original.")
        })
        ui.append(form, ui.navigationRow("↻", "Restaurar padrões", "Aplica somente ao salvar") {
            draft.putAll(LauncherGesturePolicy.defaults())
            render()
        })
        lateinit var dialog: AlertDialog
        dialog = AlertDialog.Builder(ui.context).setCustomTitle(ui.dialogHeader("Gestos e comportamento") { dialog.dismiss() })
            .setView(ScrollView(ui.context).apply { addView(form) })
            .setPositiveButton("Salvar") { _, _ ->
                val edit = prefs.edit()
                draft.forEach { (direction, selected) -> edit.putString(direction.name, selected.name) }
                edit.apply()
            }.setNegativeButton("Cancelar", null).create()
        dialog.show(); ui.style(dialog)
    }
}
