package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.graphics.drawable.ColorDrawable
import android.content.res.ColorStateList
import android.view.Gravity
import android.widget.ProgressBar
import android.widget.Toast
import alsistemas.uaisentinela.meucelular.BatteryWatchService
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.view.View
import android.graphics.Typeface
import android.text.format.DateFormat
import java.util.Date

/** Uses the HOME telemetry tick. User actions control the existing battery service; no second timer. */
internal class LauncherEnergyDialog(private val activity: Activity, private val design: LauncherDesign, private val refresh: () -> Unit, private val openSettings: () -> Unit, private val openDevice: () -> Unit) {
    private fun dp(n: Int) = LauncherDesign.dp(activity, n)
    private fun column() = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
    private fun row() = LinearLayout(activity).apply { gravity = Gravity.CENTER_VERTICAL }
    private fun label(size: Float, color: Int) = TextView(activity).apply {
        textSize = size; setTextColor(color); setPadding(0, dp(4), 0, dp(4))
    }
    private val body = column().apply { setPadding(dp(LauncherDesign.SCREEN_MARGIN_DP), 0, dp(LauncherDesign.SCREEN_MARGIN_DP), dp(LauncherDesign.SCREEN_MARGIN_DP)); setBackgroundColor(design.background) }
    private fun card(title: String) = column().apply {
        background = design.shape(activity, radius = LauncherDesign.CARD_RADIUS_DP)
        setPadding(dp(14), dp(10), dp(14), dp(12))
        if (title.isNotEmpty()) addView(label(13f, design.muted).apply { text = title })
        body.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(LauncherDesign.CARD_GAP_DP) })
    }
    private fun action(value: String) = TextView(activity).apply {
        text = value; textSize = 14f; setTextColor(design.primary); gravity = Gravity.CENTER
        minHeight = dp(48); setPadding(dp(8), dp(8), dp(8), dp(8)); isFocusable = true
        background = design.interactive(activity, design.surface, 12, true)
    }
    private val heading = label(36f, design.primary).apply { setTypeface(typeface, Typeface.BOLD) }
    private val status = label(15f, design.text)
    private val estimate = label(15f, design.text)
    private val progress = ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).apply {
        max = 100; progressTintList = ColorStateList.valueOf(design.green)
        visibility = View.GONE
    }
    private val metrics = linkedMapOf<String, TextView>()
    private val detail = label(13f, design.muted)
    private val warning = label(13f, design.text)
    private val diagnostic = label(12f, design.muted)
    private val updated = label(12f, design.muted)
    private val watchState = label(14f, design.text)
    private val watchAction = action("Ativar monitoramento")
    private val fullModule = action("Abrir Meu celular · histórico e testes")
    val dialog = Dialog(activity).apply { requestWindowFeature(android.view.Window.FEATURE_NO_TITLE) }
    init {
        val header = row().apply {
            setPadding(dp(LauncherDesign.SCREEN_MARGIN_DP), dp(8), dp(8), dp(4))
            addView(label(20f, design.text).apply { text = "Energia do celular" }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(LauncherHeaderIcons.button(activity, design, LauncherHeaderIcons.Kind.REFRESH, "Atualizar leitura", refresh), LinearLayout.LayoutParams(dp(48), dp(48)))
            addView(LauncherHeaderIcons.button(activity, design, LauncherHeaderIcons.Kind.CLOSE, "Fechar energia") { dialog.dismiss() }, LinearLayout.LayoutParams(dp(48), dp(48)))
        }
        card("Bateria").apply {
            addView(heading); addView(progress, LinearLayout.LayoutParams(-1, dp(8)))
            addView(status); addView(estimate); addView(updated)
        }
        fun metricRow(vararg keys: String) {
            val stacked = activity.resources.configuration.screenWidthDp < 360 || activity.resources.configuration.fontScale > 1.2f
            body.addView(row().apply {
                if (stacked) orientation = LinearLayout.VERTICAL
                keys.forEachIndexed { i, key ->
                    addView(column().apply {
                        background = design.shape(activity, radius = LauncherDesign.CARD_RADIUS_DP)
                        setPadding(dp(12), dp(12), dp(12), dp(12))
                        addView(label(12f, design.muted).apply { text = key })
                        addView(label(19f, design.text).apply { text = "—"; metrics[key] = this })
                    }, (if (stacked) LinearLayout.LayoutParams(-1, -2) else LinearLayout.LayoutParams(0, -2, 1f)).apply {
                        if (i > 0) { if (stacked) topMargin = dp(LauncherDesign.CARD_GAP_DP) else marginStart = dp(LauncherDesign.CARD_GAP_DP) }
                    })
                }
            }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        }
        metricRow("Corrente líquida", "Temperatura")
        metricRow("Tensão", "Potência líquida da bateria")
        card("Leitura e avisos").apply {
            addView(detail); addView(warning); addView(diagnostic)
            addView(label(12f, design.muted).apply {
                text = "A potência é líquida no terminal da bateria, não a produção do painel solar. A previsão varia conforme o consumo."
            })
        }
        card("Monitoramento").apply { addView(watchState); addView(watchAction) }
        card("Ações").apply {
            addView(fullModule)
            addView(action("Economia de energia").apply { setOnClickListener { dialog.dismiss(); openSettings() } }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        }
        dialog.setContentView(column().apply {
            setBackgroundColor(design.background)
            addView(header, LinearLayout.LayoutParams(-1, -2))
            addView(ScrollView(activity).apply { isFillViewport = true; addView(body) }, LinearLayout.LayoutParams(-1, 0, 1f))
        })
    }
    fun show() {
        dialog.show()
        dialog.window?.apply { setBackgroundDrawable(ColorDrawable(design.background)); setLayout(-1, -1) }
        renderWatch()
        watchAction.setOnClickListener {
            val state = BatteryWatchService.status(activity)
            if (state["testActive"] == true || state["notifications"] != true) {
                dialog.dismiss(); openDevice()
            } else if (state["active"] == true) {
                if (!BatteryWatchService.requestStop(activity)) Toast.makeText(activity, "Parada não confirmada", Toast.LENGTH_SHORT).show()
                renderWatch()
            } else {
                val ui = LauncherSettingsUi(activity, design)
                AlertDialog.Builder(ui.context).setTitle("Monitorar bateria em segundo plano?")
                    .setMessage("Mantém uma notificação visível e histórico privado neste aparelho, inclusive ao sair da HOME. Pode parar a qualquer momento. O Android poderá recuperar o serviço após interrupção involuntária.")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Ativar") { _, _ ->
                        if (!BatteryWatchService.requestStart(activity)) Toast.makeText(activity, "Não foi possível iniciar. Confira Meu celular.", Toast.LENGTH_SHORT).show()
                        renderWatch()
                    }.show().also(ui::style)
            }
        }
        fullModule.setOnClickListener { dialog.dismiss(); openDevice() }
    }
    private fun renderWatch() {
        val state = BatteryWatchService.status(activity)
        val active = state["active"] == true
        val test = state["testActive"] == true
        val requested = state["requested"] == true
        val visible = state["notifications"] == true
        watchState.text = when {
            test -> "Monitoramento: teste de bateria em andamento"
            active -> "Monitoramento: ativo · notificação visível"
            !visible -> "Monitoramento: notificações bloqueadas"
            requested -> "Monitoramento: interrompido · retome se desejar"
            else -> "Monitoramento: desativado"
        } + if (state["restricted"] == true) " · Android restringe segundo plano" else ""
        watchAction.text = when {
            test || !visible -> "Abrir Meu celular"
            active -> "Parar monitoramento"
            requested -> "Retomar monitoramento"
            else -> "Ativar monitoramento"
        }
    }
    fun render(reading: LauncherEnergyReading, timestamp: Long?) {
        renderWatch()
        heading.text = reading.percent?.let { "$it%" } ?: "Sem leitura"
        heading.setTextColor(if ((reading.current ?: 0.0) > 0) design.green else design.primary)
        progress.visibility = if (reading.percent == null) View.GONE else View.VISIBLE
        reading.percent?.let { progress.progress = it }
        status.text = reading.chargeStatus
        estimate.text = reading.estimate
        val values = reading.details.toMap()
        metrics.forEach { (key, view) -> view.text = values[key] ?: "Indisponível" }
        detail.text = listOf("Estado Android", "Alimentação", "Fluxo", "Origem da corrente").joinToString("\n") { "$it: ${values[it] ?: "Indisponível"}" }
        diagnostic.text = reading.sensorDiagnostic.orEmpty()
        diagnostic.visibility = if (reading.sensorDiagnostic == null) View.GONE else View.VISIBLE
        warning.text = reading.warning.orEmpty()
        warning.visibility = if (reading.warning.isNullOrBlank()) View.GONE else View.VISIBLE
        updated.text = timestamp?.let { "Leitura: ${DateFormat.getTimeFormat(body.context).format(Date(it))} · atualização a cada 15 s" } ?: "Leitura indisponível · atualização a cada 15 s"
    }
}
