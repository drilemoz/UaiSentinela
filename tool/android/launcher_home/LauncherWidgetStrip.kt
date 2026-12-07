package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.os.StatFs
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
    private val row = LinearLayout(activity).apply { gravity = Gravity.CENTER_VERTICAL }
    val view = HorizontalScrollView(activity).apply {
        isHorizontalScrollBarEnabled = false
        visibility = View.GONE
        addView(row, android.widget.FrameLayout.LayoutParams(-2, -2))
    }

    fun render(next: LauncherWidgetConfig, drawer: Boolean) {
        if (!rendered || config != next) {
            config = next
            rendered = true
            row.removeAllViews()
            widgetText = null
            if (config.widget != HomeWidget.NONE) {
                widgetText = tile(config.widget.label, false).also { addTile(it) }
            }
            config.shortcuts.forEach { shortcut ->
                val tile = tile(shortcut.label, true)
                tile.setOnClickListener { open(shortcut) }
                addTile(tile)
            }
        }
        view.visibility = if (drawer || !config.visible) View.GONE else View.VISIBLE
        refresh()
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

    /** Called only by the existing foreground cycle or a deliberate UI refresh. */
    fun refresh() {
        if (view.visibility != View.VISIBLE) return
        val target = widgetText ?: return
        target.text = when (config.widget) {
            HomeWidget.DEVICE -> deviceText()
            HomeWidget.UPTIME -> "Tempo ligado\n${LauncherWidgetPolicy.uptimeLabel(SystemClock.elapsedRealtime())}"
            HomeWidget.NONE -> ""
        }
    }

    private fun deviceText(): String {
        val ram = runCatching {
            val manager = activity.getSystemService(ActivityManager::class.java) ?: error("Sem serviço")
            val info = ActivityManager.MemoryInfo()
            manager.getMemoryInfo(info)
            check(info.totalMem > 0L && info.availMem in 0L..info.totalMem)
            "${size(info.availMem)} / ${size(info.totalMem)}"
        }.getOrDefault("indisponível")
        val storage = runCatching {
            val stat = StatFs(activity.filesDir.absolutePath)
            check(stat.totalBytes > 0L && stat.availableBytes in 0L..stat.totalBytes)
            size(stat.availableBytes)
        }.getOrDefault("indisponível")
        return "RAM disponível: $ram\nEspaço interno disponível: $storage"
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
