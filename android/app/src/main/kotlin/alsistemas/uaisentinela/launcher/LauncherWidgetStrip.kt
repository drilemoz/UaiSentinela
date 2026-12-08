package alsistemas.uaisentinela.launcher

import android.app.Activity
import alsistemas.uaisentinela.meucelular.SharedDeviceResources
import android.content.Intent
import android.os.SystemClock
import android.provider.Settings
import android.text.format.Formatter
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView

/** One optional compact horizontal row. No separate polling, service, or external widget binding. */
internal class LauncherWidgetStrip(
    private val activity: Activity,
    private val design: LauncherDesign,
    private val onEnergy: () -> Unit,
    private val onUpdates: () -> Unit,
    private val onModule: (LauncherModule) -> Unit,
    private val onSync: () -> Unit,
    private val onSettings: (Intent) -> Unit
) {
    private fun dp(value: Int) = LauncherDesign.dp(activity, value)
    private var config = LauncherWidgetConfig()
    private var widgetText: TextView? = null
    private var rendered = false
    private var lastRefresh: Long? = null
    private val row = LinearLayout(activity).apply { gravity = Gravity.CENTER_VERTICAL }
    val view = HorizontalScrollView(activity).apply {
        isHorizontalScrollBarEnabled = false
        visibility = View.GONE
        addView(row, android.widget.FrameLayout.LayoutParams(-2, -2))
    }

    fun render(next: LauncherWidgetConfig, drawer: Boolean) {
        if (!rendered || config != next) {
            config = next
            lastRefresh = null
            rendered = true
            row.removeAllViews()
            widgetText = null
            if (config.widget != HomeWidget.NONE) {
                val energy = config.widget == HomeWidget.ENERGY
                val device = config.widget == HomeWidget.DEVICE
                val uptime = config.widget == HomeWidget.UPTIME
                val maps = config.widget == HomeWidget.MAPS
                val trips = config.widget == HomeWidget.TRIPS
                val cameras = config.widget == HomeWidget.CAMERAS
                val monitor = config.widget == HomeWidget.MONITOR
                val label = when {
                    trips -> "${config.widget.label}\n${LauncherModule.TRIPS.description}"
                    cameras -> "${config.widget.label}\n${LauncherModule.CAMERAS.description}"
                    monitor -> "${config.widget.label}\nConexão e análise por IA"
                    else -> config.widget.label
                }
                widgetText = tile(label, energy || device || uptime || maps || trips || cameras || monitor).also {
                    if (energy) it.setOnClickListener { onEnergy() }
                    if (device) it.setOnClickListener { onModule(LauncherModule.DEVICE) }
                    if (uptime) it.setOnClickListener { onModule(LauncherModule.HEALTH) }
                    if (maps) it.setOnClickListener { onModule(LauncherModule.MAPS) }
                    if (trips) it.setOnClickListener { onModule(LauncherModule.TRIPS) }
                    if (cameras) it.setOnClickListener { onModule(LauncherModule.CAMERAS) }
                    if (monitor) it.setOnClickListener { onModule(LauncherModule.MONITOR) }
                    addTile(it)
                }
            }
            config.shortcuts.forEach { shortcut ->
                val tile = tile(shortcut.label, true)
                tile.setOnClickListener { open(shortcut) }
                addTile(tile)
            }
        }
        val wasVisible = view.visibility == View.VISIBLE
        view.visibility = if (drawer || !config.visible) View.GONE else View.VISIBLE
        if (!wasVisible || view.visibility != View.VISIBLE) lastRefresh = null
    }

    private fun tile(value: String, clickable: Boolean) = TextView(activity).apply {
        text = value
        textSize = 13f
        setTextColor(if (clickable) design.primary else design.text)
        background = design.shape(activity, if (clickable) design.raised else design.surface, radius = 14)
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(56)
        setPadding(dp(12), dp(6), dp(12), dp(6))
        isFocusable = clickable
        isClickable = clickable
    }

    private fun addTile(tile: TextView) {
        row.addView(tile, LinearLayout.LayoutParams(-2, -2).apply {
            marginEnd = dp(6)
            bottomMargin = dp(6)
        })
    }

    fun energyVisible(): Boolean = view.visibility == View.VISIBLE &&
        config.widget == HomeWidget.ENERGY && widgetText != null

    /** The activity supplies the same sample used by the quick panel and dashboard. */
    fun renderEnergy(reading: LauncherEnergyReading) {
        if (!energyVisible()) return
        val target = widgetText ?: return
        val value = reading.widgetSummary
        if (target.text.toString() != value) target.text = value
    }

    private fun refreshInterval(): Long? = if (view.visibility != View.VISIBLE || widgetText == null) null else when (config.widget) {
        HomeWidget.DEVICE -> LauncherRefreshPolicy.DEVICE_MS
        HomeWidget.UPTIME -> LauncherRefreshPolicy.UPTIME_MS
        HomeWidget.MAPS -> null
        HomeWidget.TRIPS -> null
        HomeWidget.CAMERAS, HomeWidget.MONITOR -> null
        HomeWidget.NONE, HomeWidget.ENERGY -> null
    }

    /** Refresh on returning to HOME without another timer. */
    fun invalidateReading() { lastRefresh = null }

    fun refreshDelay(): Long? = refreshInterval()?.let {
        LauncherRefreshPolicy.remaining(lastRefresh, SystemClock.elapsedRealtime(), it)
    }

    /** Called only by the existing foreground cycle or a deliberate UI refresh. */
    fun refresh() {
        if (view.visibility != View.VISIBLE) return
        val target = widgetText ?: return
        val interval = refreshInterval() ?: return
        val now = SystemClock.elapsedRealtime()
        if (!LauncherRefreshPolicy.due(lastRefresh, now, interval)) return
        lastRefresh = now
        val value = when (config.widget) {
            HomeWidget.DEVICE -> deviceText()
            HomeWidget.UPTIME -> "Tempo ligado\n${LauncherWidgetPolicy.uptimeLabel(SystemClock.elapsedRealtime())}"
            HomeWidget.MAPS -> config.widget.label
            HomeWidget.TRIPS -> config.widget.label
            HomeWidget.CAMERAS, HomeWidget.MONITOR -> config.widget.label
            HomeWidget.NONE, HomeWidget.ENERGY -> ""
        }
        if (target.text.toString() != value) target.text = value
    }

    private fun deviceText(): String {
        val resources = SharedDeviceResources.snapshot(activity)
        val ram = LauncherResourceReading(resources.availableMemory, resources.totalMemory)
        val storage = LauncherResourceReading(resources.availableStorage, resources.totalStorage)
        return "${ram.summary("RAM", ::size)}\n${storage.summary("Espaço interno", ::size)}"
    }

    private fun size(bytes: Long) = Formatter.formatShortFileSize(activity, bytes)

    private fun open(shortcut: HomeShortcut) {
        when (shortcut) {
            HomeShortcut.ENERGY -> onEnergy()
            HomeShortcut.UPDATES -> onUpdates()
            HomeShortcut.AL_SYSTEMS -> onSync()
            HomeShortcut.INTERNET -> onSettings(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY))
            HomeShortcut.BLUETOOTH -> onSettings(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            HomeShortcut.DISPLAY -> onSettings(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            HomeShortcut.SOUND -> onSettings(Intent(Settings.ACTION_SOUND_SETTINGS))
            HomeShortcut.STORAGE -> onSettings(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
            else -> shortcut.module?.let(onModule)
        }
    }
}
