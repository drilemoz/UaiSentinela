package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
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
internal class LauncherEnergyDialog(private val activity: Activity, private val design: LauncherDesign, private val refresh: () -> Unit, openSettings: () -> Unit, private val openDevice: () -> Unit) {
    private fun dp(n: Int) = LauncherDesign.dp(activity, n)
    private val body = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), dp(16))
    }
    private fun label(size: Float, color: Int) = TextView(activity).apply {
        textSize = size
        setTextColor(color)
        setPadding(0, dp(5), 0, dp(5))
        body.addView(this, LinearLayout.LayoutParams(-1, -2))
    }
    private val heading = label(28f, design.primary).apply { setTypeface(typeface, Typeface.BOLD) }
    private val rows = List(10) { label(15f, design.text) }
    private val warning = label(13f, design.muted)
    private val diagnostic = label(12f, design.muted)
    private val note = label(12f, design.muted).apply {
        text = "A potência é líquida no terminal da bateria, não a produção do painel solar. A previsão varia conforme o consumo."
    }
    private val updated = label(12f, design.muted)
    private val watchState = label(14f, design.text)
    private val watchAction = android.widget.Button(activity).apply {
        setAllCaps(false)
        body.addView(this, LinearLayout.LayoutParams(-1, -2))
    }
    private val fullModule = android.widget.Button(activity).apply {
        text = "Abrir Meu celular — histórico e testes"
        setAllCaps(false)
        body.addView(this, LinearLayout.LayoutParams(-1, -2))
    }
    val dialog: AlertDialog = AlertDialog.Builder(activity).setTitle("Energia do celular")
        .setView(ScrollView(activity).apply { addView(body) })
        .setPositiveButton("Fechar", null)
        .setNeutralButton("Atualizar", null)
        .setNegativeButton("Economia de energia") { _, _ -> openSettings() }
        .create()
    fun show() {
        dialog.show()
        renderWatch()
        watchAction.setOnClickListener {
            val state = BatteryWatchService.status(activity)
            if (state["testActive"] == true || state["notifications"] != true) {
                dialog.dismiss(); openDevice()
            } else if (state["active"] == true) {
                if (!BatteryWatchService.requestStop(activity)) Toast.makeText(activity, "Parada não confirmada", Toast.LENGTH_SHORT).show()
                renderWatch()
            } else {
                AlertDialog.Builder(activity).setTitle("Monitorar bateria em segundo plano?")
                    .setMessage("Mantém uma notificação visível e histórico privado neste aparelho, inclusive ao sair da HOME. Pode parar a qualquer momento. O Android poderá recuperar o serviço após interrupção involuntária.")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Ativar") { _, _ ->
                        if (!BatteryWatchService.requestStart(activity)) Toast.makeText(activity, "Não foi possível iniciar. Confira Meu celular.", Toast.LENGTH_SHORT).show()
                        renderWatch()
                    }.show()
            }
        }
        fullModule.setOnClickListener { dialog.dismiss(); openDevice() }
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener { refresh() }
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
        rows.zip(reading.details).forEach { (view, item) -> view.text = "${item.first}: ${item.second}" }
        diagnostic.text = reading.sensorDiagnostic.orEmpty()
        diagnostic.visibility = if (reading.sensorDiagnostic == null) View.GONE else View.VISIBLE
        warning.text = reading.warning.orEmpty()
        warning.visibility = if (reading.warning.isNullOrBlank()) View.GONE else View.VISIBLE
        updated.text = timestamp?.let { "Leitura: ${DateFormat.getTimeFormat(body.context).format(Date(it))} · atualização a cada 15 s" } ?: "Leitura indisponível · atualização a cada 15 s"
    }
}
