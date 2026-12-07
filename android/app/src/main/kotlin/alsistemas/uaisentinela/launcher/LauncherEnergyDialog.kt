package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.view.View
import android.graphics.Typeface
import android.text.format.DateFormat
import java.util.Date

/** Uses the HOME telemetry tick; never starts Flutter, a service or a second timer. */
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
    private val note = label(12f, design.muted).apply {
        text = "A potência é líquida no terminal da bateria, não a produção do painel solar. A previsão varia conforme o consumo."
    }
    private val updated = label(12f, design.muted)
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
        fullModule.setOnClickListener { dialog.dismiss(); openDevice() }
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener { refresh() }
    }
    fun render(reading: LauncherEnergyReading, timestamp: Long?) {
        heading.text = reading.percent?.let { "$it%" } ?: "Sem leitura"
        heading.setTextColor(if ((reading.current ?: 0.0) > 0) design.green else design.primary)
        rows.zip(reading.details).forEach { (view, item) -> view.text = "${item.first}: ${item.second}" }
        warning.text = reading.warning.orEmpty()
        warning.visibility = if (reading.warning.isNullOrBlank()) View.GONE else View.VISIBLE
        updated.text = timestamp?.let { "Leitura: ${DateFormat.getTimeFormat(body.context).format(Date(it))} · atualização a cada 15 s" } ?: "Leitura indisponível · atualização a cada 15 s"
    }
}
