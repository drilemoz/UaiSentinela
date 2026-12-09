package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.widget.LinearLayout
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
        val form = ui.column().apply { setPadding(ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8), ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8)) }
        form.addView(ui.heading("Widget interno"))
        val choices = HomeWidget.values().toList()
        val widget = ui.selector(form, "Conteúdo", choices.map { it.label }, choices.indexOf(current.widget))
        form.addView(ui.heading("Atalhos rápidos"))
        val count = ui.status("")
        ui.append(form, count)
        var order = current.shortcuts.distinct().take(LauncherWidgetPolicy.MAX_SHORTCUTS)
        val orderPanel = ui.column()
        form.addView(ui.heading("Ordem na tela inicial"))
        ui.append(form, orderPanel)
        val checks = LauncherWidgetPolicy.shortcutGroups().flatMap { (title, shortcuts) ->
            form.addView(ui.heading(title))
            shortcuts.map { shortcut ->
                shortcut to ui.switch(form, shortcut.label, shortcut in order)
            }
        }
        fun renderOrder() {
            orderPanel.removeAllViews()
            if (order.isEmpty()) {
                ui.append(orderPanel, ui.label("Nenhum atalho selecionado", 13f, true))
            }
            order.forEachIndexed { index, shortcut ->
                val row = LinearLayout(ui.context).apply { gravity = android.view.Gravity.CENTER_VERTICAL }
                row.addView(ui.label("${index + 1}. ${shortcut.label}"), LinearLayout.LayoutParams(0, -2, 1f))
                val up = ui.button("↑", "Mover ${shortcut.label} para antes") {
                    order = LauncherWidgetPolicy.moveShortcut(order, shortcut, -1)
                    renderOrder()
                }.apply { isEnabled = index > 0 }
                val down = ui.button("↓", "Mover ${shortcut.label} para depois") {
                    order = LauncherWidgetPolicy.moveShortcut(order, shortcut, 1)
                    renderOrder()
                }.apply { isEnabled = index < order.lastIndex }
                row.addView(up, LinearLayout.LayoutParams(-2, -2))
                row.addView(down, LinearLayout.LayoutParams(-2, -2))
                ui.append(orderPanel, row)
            }
        }
        fun refresh() {
            val selected = checks.filter { it.second.isChecked }.map { it.first }
            order = LauncherWidgetPolicy.selectedOrder(order, selected)
            val total = checks.count { it.second.isChecked }
            count.text = "$total de ${LauncherWidgetPolicy.MAX_SHORTCUTS} selecionados"
            checks.forEach { (_, control) -> control.isEnabled = control.isChecked || total < LauncherWidgetPolicy.MAX_SHORTCUTS }
            renderOrder()
        }
        checks.forEach { (_, control) -> control.setOnCheckedChangeListener { _, _ -> refresh() } }
        refresh()
        ui.append(form, ui.helpRow("Sobre os atalhos") {
            ui.help("Widgets e atalhos", "Escolha um widget interno e até quatro atalhos. O relógio e o widget externo têm ajustes próprios. Energia e autonomia usa a leitura compartilhada da bateria; toque no widget para abrir o painel. Memória e armazenamento abre Meu celular; Tempo ligado abre Saúde do sistema. Mapas e localização abre o mapa existente, sem consultar GPS na HOME. Planejamento de viagem abre o editor e a biblioteca de viagens já existentes, sem carregar rotas na HOME. Câmeras abre a central de câmeras; Monitoramento abre a configuração de conexão e análise por IA. Nenhum deles consulta câmeras enquanto estiver na HOME. Histórico, Galeria e Estatísticas abrem as telas existentes, sem consultar registros ou câmeras na HOME. Use as setas para ordenar os atalhos selecionados. As escolhas só são aplicadas ao salvar.")
        })
        lateinit var dialog: AlertDialog
        dialog = AlertDialog.Builder(ui.context).setCustomTitle(ui.dialogHeader("Widgets e atalhos") { dialog.dismiss() })
            .setView(ScrollView(ui.context).apply { addView(form) })
            .setPositiveButton("Salvar", null)
            .setNeutralButton("Limpar", null)
            .setNegativeButton("Cancelar", null).create()
        dialog.setOnShowListener {
            ui.style(dialog)
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                widget.setSelection(0)
                order = emptyList()
                checks.forEach { (_, control) -> control.isChecked = false }
                refresh()
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val selected = checks.filter { it.second.isChecked }.map { it.first }
                if (!LauncherWidgetPolicy.canSave(selected)) {
                    Toast.makeText(activity, "Selecione até quatro atalhos", Toast.LENGTH_SHORT).show()
                } else {
                    val savedOrder = LauncherWidgetPolicy.selectedOrder(order, selected)
                    onSave(LauncherWidgetConfig(choices[widget.selectedItemPosition], savedOrder))
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }
}
