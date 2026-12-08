package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.widget.ScrollView
import android.widget.Toast

/** Separate preferences; restoring appearance never changes widget choices. */
internal object LauncherWidgetSettings {
    private const val FILE = "launcher_widgets"

    fun read(context: Context): LauncherWidgetConfig {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        return LauncherWidgetPolicy.decode(
            runCatching { prefs.getString("widget", "none") }.getOrNull(),
            runCatching { prefs.getString("shortcuts", "") }.getOrNull()
        )
    }

    fun save(context: Context, config: LauncherWidgetConfig) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putString("widget", config.widget.id)
            .putString("shortcuts", LauncherWidgetPolicy.encode(config)).apply()
    }

    fun show(activity: Activity, current: LauncherWidgetConfig, onSave: (LauncherWidgetConfig) -> Unit) {
        val ui = LauncherSettingsUi(activity, LauncherDesign.read(activity))
        val form = ui.column().apply { setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)) }
        form.addView(ui.heading("Widget interno"))
        val choices = HomeWidget.values().toList()
        val widget = ui.selector(form, "Conteúdo", choices.map { it.label }, choices.indexOf(current.widget))
        form.addView(ui.heading("Atalhos rápidos"))
        val count = ui.status("")
        ui.append(form, count)
        val checks = HomeShortcut.values().map { shortcut ->
            shortcut to ui.switch(form, shortcut.label, shortcut in current.shortcuts)
        }
        fun refresh() {
            val total = checks.count { it.second.isChecked }
            count.text = "$total de ${LauncherWidgetPolicy.MAX_SHORTCUTS} selecionados"
            checks.forEach { (_, control) -> control.isEnabled = control.isChecked || total < LauncherWidgetPolicy.MAX_SHORTCUTS }
        }
        checks.forEach { (_, control) -> control.setOnCheckedChangeListener { _, _ -> refresh() } }
        refresh()
        ui.append(form, ui.helpRow("Sobre os atalhos") {
            ui.help("Widgets e atalhos", "Escolha um widget interno e até quatro atalhos. O relógio e o widget externo têm ajustes próprios. Energia e autonomia usa a leitura compartilhada da bateria; toque no widget para abrir o painel. Memória e armazenamento abre Meu celular; Tempo ligado abre Saúde do sistema. Mapas e localização abre o mapa existente, sem consultar GPS na HOME. Planejamento de viagem abre o editor e a biblioteca de viagens já existentes, sem carregar rotas na HOME. Câmeras abre a central de câmeras; Monitoramento abre a configuração de conexão e análise por IA. Nenhum deles consulta câmeras enquanto estiver na HOME. As escolhas só são aplicadas ao salvar.")
        })
        val dialog = AlertDialog.Builder(ui.context).setTitle("Widgets e atalhos")
            .setView(ScrollView(ui.context).apply { addView(form) })
            .setPositiveButton("Salvar", null)
            .setNeutralButton("Limpar", null)
            .setNegativeButton("Cancelar", null).create()
        dialog.setOnShowListener {
            ui.style(dialog)
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                widget.setSelection(0)
                checks.forEach { (_, control) -> control.isChecked = false }
                refresh()
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val selected = checks.filter { it.second.isChecked }.map { it.first }
                if (!LauncherWidgetPolicy.canSave(selected)) {
                    Toast.makeText(activity, "Selecione até quatro atalhos", Toast.LENGTH_SHORT).show()
                } else {
                    val order = (current.shortcuts.filter { it in selected } + selected).distinct()
                    onSave(LauncherWidgetConfig(choices[widget.selectedItemPosition], order))
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }
}
