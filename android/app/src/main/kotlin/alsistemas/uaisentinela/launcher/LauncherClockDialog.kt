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
    private val refresh: () -> Unit,
    private val openEnergy: () -> Unit, private val openSync: () -> Unit) {
    val dialog = Dialog(activity).apply { requestWindowFeature(android.view.Window.FEATURE_NO_TITLE) }
    private fun dp(n: Int) = LauncherDesign.dp(activity, n)
    private fun column() = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
    private fun row() = LinearLayout(activity).apply { gravity = Gravity.CENTER_VERTICAL }
    private fun text(value: String, size: Float = 14f, color: Int = design.text) = TextView(activity).apply {
        this.text = value; textSize = size; setTextColor(color)
    }
    private fun icon(kind: LauncherHeaderIcons.Kind, description: String, callback: () -> Unit) =
        LauncherHeaderIcons.button(activity, design, kind, description, callback)
    private fun LinearLayout.openCard(description: String, callback: () -> Unit) {
        background = design.interactive(activity, design.surface, LauncherDesign.CARD_RADIUS_DP, true)
        isFocusable = true; contentDescription = description
        setOnClickListener { callback() }
    }
    private val root = column().apply { setPadding(dp(LauncherDesign.SCREEN_MARGIN_DP), 0, dp(LauncherDesign.SCREEN_MARGIN_DP), dp(LauncherDesign.SCREEN_MARGIN_DP)); setBackgroundColor(design.background) }
    private fun card(title: String): LinearLayout = column().apply {
        background = design.shape(activity, radius = LauncherDesign.CARD_RADIUS_DP)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        if (title.isNotEmpty()) addView(text(title, 15f, design.muted))
        root.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(LauncherDesign.CARD_GAP_DP) })
    }
    private lateinit var weatherRefresh: ImageButton
    private lateinit var weatherState: TextView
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
        val header = row().apply {
            setPadding(dp(LauncherDesign.SCREEN_MARGIN_DP), dp(8), dp(8), dp(4))
            addView(text("Relógio", 20f), LinearLayout.LayoutParams(0, -2, 1f))
            addView(icon(LauncherHeaderIcons.Kind.CLOSE, "Fechar relógio") { dialog.dismiss() }, LinearLayout.LayoutParams(dp(48), dp(48)))
        }
        root.addView(TextClock(activity).apply {
            format12Hour = "h:mm:ss a"; format24Hour = "HH:mm:ss"; textSize = 48f
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL); gravity = Gravity.CENTER
            setTextColor(design.text); setPadding(0, dp(18), 0, dp(4))
        })
        root.addView(TextClock(activity).apply {
            format12Hour = "EEEE, d 'de' MMMM"; format24Hour = format12Hour
            gravity = Gravity.CENTER; textSize = 15f; setTextColor(design.muted)
        })
        card("").apply {
            addView(row().apply {
                addView(text("Previsão do tempo", 15f, design.muted), LinearLayout.LayoutParams(0, -2, 1f))
                weatherRefresh = icon(LauncherHeaderIcons.Kind.REFRESH, "Atualizar previsão", refresh)
                addView(weatherRefresh, LinearLayout.LayoutParams(dp(48), dp(48)))
            })
            weatherState = text("Consultando cache…", 12f, design.muted).also { addView(it) }
            weatherTitle = text("Consultando cache…", 30f).also { addView(it) }
            weatherDetail = text("Última localização consultada", 12f, design.muted).also { addView(it) }
            hours = row()
            addView(HorizontalScrollView(activity).apply { isHorizontalScrollBarEnabled = false; addView(hours) }, LinearLayout.LayoutParams(-1, -2))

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
            openCard("Abrir detalhes da bateria") { dialog.dismiss(); openEnergy() }
        }
        card("AL Sistemas").apply {
            sync = text("Consultando vínculo local…", 14f).also { addView(it) }
            addView(text("Estado local, sem confirmar conexão ativa.", 11f, design.muted))
            openCard("Abrir central de sincronização AL Sistemas") { dialog.dismiss(); openSync() }
        }
        dialog.setContentView(column().apply {
            setBackgroundColor(design.background)
            addView(header, LinearLayout.LayoutParams(-1, -2))
            addView(ScrollView(activity).apply { isFillViewport = true; addView(root) }, LinearLayout.LayoutParams(-1, 0, 1f))
        })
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
    fun renderWeatherBusy(busy: Boolean) {
        weatherRefresh.isEnabled = !busy
        weatherRefresh.alpha = if (busy) 0.45f else 1f
        weatherState.text = if (busy) "Consultando previsão…" else if (lastWeather == null) "Sem previsão disponível" else "Último cache disponível"
    }
    fun renderSync(value: String) { sync.text = value.removePrefix("AL Sistemas\n") }
    fun renderWeather(snapshot: LauncherWeatherSnapshot?) {
        if (weatherRefresh.isEnabled) weatherState.text = if (snapshot == null) "Sem previsão disponível" else "Último cache disponível"
        val same = weatherRendered && lastWeather == snapshot
        if (same && snapshot == null) return
        weatherRendered = true; lastWeather = snapshot
        if (!same) hours.removeAllViews()
        if (snapshot == null) { weatherTitle.text = "Clima indisponível"; weatherDetail.text = "Sem cache disponível. Consulte a localização no módulo Mapas e tente atualizar."; return }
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
