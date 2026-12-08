package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.Dialog
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Native foreground panel. Reuses the HOME's weather and battery refresh loops. */
internal class LauncherClockDialog(private val activity: Activity, private val design: LauncherDesign,
    private val refresh: () -> Unit, private val openMaps: () -> Unit,
    private val openEnergy: () -> Unit, private val openSync: () -> Unit) {
    val dialog = Dialog(activity)
    private fun dp(n: Int) = LauncherDesign.dp(activity, n)
    private fun column() = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
    private fun row() = LinearLayout(activity).apply { gravity = Gravity.CENTER_VERTICAL }
    private fun text(value: String, size: Float = 14f, color: Int = design.text) = TextView(activity).apply {
        this.text = value; textSize = size; setTextColor(color)
    }
    private fun action(value: String, callback: () -> Unit) = text(value, 14f, design.primary).apply {
        gravity = Gravity.CENTER; minHeight = dp(48); setPadding(dp(12), 0, dp(12), 0)
        background = design.interactive(activity, design.raised, 18, false)
        isFocusable = true; setOnClickListener { callback() }
    }
    private val root = column().apply { setPadding(dp(16), dp(12), dp(16), dp(20)); setBackgroundColor(design.background) }
    private fun card(title: String): LinearLayout = column().apply {
        background = design.shape(activity, radius = 24, outlined = false)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        addView(text(title, 15f, design.muted))
        root.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
    }
    private lateinit var weatherTitle: TextView
    private lateinit var weatherDetail: TextView
    private lateinit var hours: LinearLayout
    private lateinit var energy: TextView
    private lateinit var energyStatus: TextView
    private lateinit var energyProgress: ProgressBar
    private lateinit var energyCurrent: TextView
    private lateinit var energyTemperature: TextView
    private lateinit var energyPower: TextView
    private lateinit var energyEstimate: TextView
    private lateinit var sync: TextView
    private var lastWeather: LauncherWeatherSnapshot? = null
    private var weatherRendered = false
    init {
        root.addView(row().apply {
            addView(action("‹ Voltar") { dialog.dismiss() })
            addView(text("Relógio", 20f).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(0, -2, 1f))
        })
        root.addView(TextClock(activity).apply {
            format12Hour = "h:mm:ss a"; format24Hour = "HH:mm:ss"; textSize = 48f
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL); gravity = Gravity.CENTER
            setTextColor(design.text); setPadding(0, dp(18), 0, dp(4))
        })
        root.addView(TextClock(activity).apply {
            format12Hour = "EEEE, d 'de' MMMM"; format24Hour = format12Hour
            gravity = Gravity.CENTER; textSize = 15f; setTextColor(design.muted)
        })
        card("Previsão do tempo").apply {
            weatherTitle = text("Consultando cache…", 30f).also { addView(it) }
            weatherDetail = text("Última localização consultada", 12f, design.muted).also { addView(it) }
            hours = row()
            addView(HorizontalScrollView(activity).apply { isHorizontalScrollBarEnabled = false; addView(hours) }, LinearLayout.LayoutParams(-1, -2))
            addView(action("↻ Atualizar previsão", refresh))
            addView(action("Abrir Mapas · localização e provedor") { dialog.dismiss(); openMaps() })
        }
        card("Bateria").apply {
            addView(row().apply {
                energy = text("—%", 32f).also { addView(it, LinearLayout.LayoutParams(0, -2, 1f)) }
                energyStatus = text("Lendo bateria…", 13f, design.muted).also { addView(it, LinearLayout.LayoutParams(0, -2, 1f)) }
            })
            energyProgress = ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 100; progressTintList = android.content.res.ColorStateList.valueOf(design.green)
                visibility = android.view.View.GONE
            }
            addView(energyProgress, LinearLayout.LayoutParams(-1, dp(8)))
            energyEstimate = text("Previsão indisponível", 14f, design.muted).also { addView(it) }
            addView(row().apply {
                fun metric(label: String, assign: (TextView) -> Unit) {
                    addView(column().apply {
                        setPadding(0, dp(8), dp(4), dp(4))
                        assign(text("—", 15f).also { addView(it) })
                        addView(text(label, 11f, design.muted))
                    }, LinearLayout.LayoutParams(0, -2, 1f))
                }
                metric("Corrente líquida") { energyCurrent = it }
                metric("Temperatura") { energyTemperature = it }
                metric("Potência líquida") { energyPower = it }
            })
            addView(action("Detalhes de energia  ›") { dialog.dismiss(); openEnergy() })
        }
        card("AL Sistemas").apply {
            sync = text("Consultando vínculo local…", 14f).also { addView(it) }
            addView(text("Estado local, sem confirmar conexão ativa.", 11f, design.muted))
            addView(action("Abrir AL Sistemas  ›") { dialog.dismiss(); openSync() })
        }
        dialog.setContentView(ScrollView(activity).apply { isFillViewport = true; addView(root) })
    }
    fun show() {
        dialog.show()
        dialog.window?.apply { setBackgroundDrawable(ColorDrawable(design.background)); setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT) }
        if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
            root.alpha = 0.88f
            root.translationY = dp(8).toFloat()
            root.animate().alpha(1f).translationY(0f).setDuration(150L)
                .setInterpolator(android.view.animation.DecelerateInterpolator()).start()
        }
    }
    fun renderBattery(reading: LauncherEnergyReading) {
        energy.text = (if (reading.charging && !reading.full) "ϟ " else "") + (reading.percent?.let { "$it%" } ?: "—%")
        energyStatus.text = reading.chargeStatus
        energyProgress.visibility = if (reading.percent == null) android.view.View.GONE else android.view.View.VISIBLE
        reading.percent?.let { energyProgress.progress = it }
        energyCurrent.text = reading.current?.let { reading.currentLabel } ?: "—"
        energyTemperature.text = reading.temperatureLabel
        energyPower.text = reading.powerLabel
        energyEstimate.text = reading.estimate
    }
    fun renderSync(value: String) { sync.text = value.removePrefix("AL Sistemas\n") }
    fun renderWeather(snapshot: LauncherWeatherSnapshot?) {
        val same = weatherRendered && lastWeather == snapshot
        if (same && snapshot == null) return
        weatherRendered = true; lastWeather = snapshot
        if (!same) hours.removeAllViews()
        if (snapshot == null) { weatherTitle.text = "Clima indisponível"; weatherDetail.text = "Consulte a localização e a previsão em Mapas."; return }
        val fmt = SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR"))
        weatherTitle.text = "${LauncherWeatherPolicy.condition(snapshot.code)} ${String.format(Locale("pt", "BR"), "%.1f", snapshot.temperature)} °C"
        weatherDetail.text = "${LauncherWeatherPolicy.description(snapshot.code)} · Cache · ${fmt.format(Date(snapshot.updated))}" + if (LauncherWeatherPolicy.stale(snapshot.updated, System.currentTimeMillis())) " · desatualizado" else ""
        if (same) return
        val hourFormat = SimpleDateFormat("HH:mm", Locale("pt", "BR"))
        snapshot.hours.forEach { h ->
            val tile = column().apply {
                gravity = Gravity.CENTER; setPadding(dp(8), dp(12), dp(8), dp(12))
                addView(text(hourFormat.format(Date(h.time)), 12f, design.muted).apply { gravity = Gravity.CENTER })
                addView(text(LauncherWeatherPolicy.condition(h.code).ifBlank { "—" }, 24f).apply { gravity = Gravity.CENTER })
                addView(text(h.temperature?.let { "${kotlin.math.round(it).toInt()}°" } ?: "—", 18f).apply { gravity = Gravity.CENTER })
                addView(text(h.rain?.let { "${kotlin.math.round(it).toInt()}% chuva" } ?: "—", 11f, design.primary).apply { gravity = Gravity.CENTER })
            }
            hours.addView(tile, LinearLayout.LayoutParams(dp(80), -2))
        }
    }
}
