package alsistemas.uaisentinela.launcher

import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/** Owns clock appearance and render cache, not placement, lifecycle or preferences. */
internal class LauncherClockRenderer {
    private var appliedClockSize = -1
    private var appliedClockStyle: LauncherClockStyle? = null
    private var appliedClockFrame: LauncherClockStylePolicy.Frame? = null

    data class Views(val clock: LinearLayout, val weather: TextView, val charging: TextView)

    fun build(context: Context, design: LauncherDesign, weatherVisible: Boolean,
              openClock: () -> Unit, beginDrag: () -> Unit): Views {
        fun dp(value: Int) = LauncherDesign.dp(context, value)
        fun label(value: String, size: Float, color: Int) = TextView(context).apply {
            text = value; textSize = size; setTextColor(color)
        }
        lateinit var desktopWeather: TextView
        lateinit var desktopCharging: TextView
        val desktopClock = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(2), dp(4), dp(2))
            addView(android.widget.TextClock(context).apply {
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
                maxLines = 1
            }, LinearLayout.LayoutParams(-1, 0, 3f))
            addView(android.widget.TextClock(context).apply {
                format12Hour = "EEEE, d 'de' MMMM"; format24Hour = format12Hour
                gravity = Gravity.CENTER; maxLines = 1
                setAutoSizeTextTypeUniformWithConfiguration(8, 16, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
            }, LinearLayout.LayoutParams(-1, 0, 1f))
            desktopWeather = label("Clima · abrir para atualizar", 12f, design.muted).apply {
                gravity = Gravity.CENTER; maxLines = 1
                setAutoSizeTextTypeUniformWithConfiguration(8, 13, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                visibility = if (weatherVisible) View.VISIBLE else View.GONE
            }
            addView(desktopWeather, LinearLayout.LayoutParams(-1, 0, 1f))
            desktopCharging = label("", 12f, design.text).apply {
                gravity = Gravity.CENTER; maxLines = 1; visibility = View.GONE
                setAutoSizeTextTypeUniformWithConfiguration(8, 13, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
            }
            addView(desktopCharging, LinearLayout.LayoutParams(-1, 0, 1f))
            contentDescription = "Relógio; toque para abrir central, mantenha pressionado para mover"
            isFocusable = true
            setOnClickListener { openClock() }
            setOnLongClickListener { beginDrag(); true }
        }
        appliedClockStyle = null; appliedClockFrame = null; appliedClockSize = -1
        return Views(desktopClock, desktopWeather, desktopCharging)
    }

    fun invalidateFrame() { appliedClockFrame = null }

    fun render(desktopClock: LinearLayout, config: LauncherClockConfig, style: LauncherClockStyle,
               design: LauncherDesign, editing: Boolean, wallpaperLabel: (TextView, Int) -> Unit) {
        fun dp(value: Int) = LauncherDesign.dp(desktopClock.context, value)
        val time = desktopClock.getChildAt(0) as android.widget.TextClock
        val dateView = desktopClock.getChildAt(1) as android.widget.TextClock
        if (appliedClockStyle != style) {
            time.typeface = clockTypeface(style.font)
            time.format12Hour = LauncherClockStylePolicy.timePattern(style, false)
            time.format24Hour = LauncherClockStylePolicy.timePattern(style, true)
            val pattern = LauncherClockStylePolicy.datePattern(style)
            dateView.format12Hour = pattern; dateView.format24Hour = pattern
            dateView.visibility = if (style.date == "hidden") View.GONE else View.VISIBLE
            appliedClockStyle = style
        }
        for (view in listOf(time, dateView)) {
            wallpaperLabel(view, design.text)
            if (style.color != "auto") {
                val color = LauncherClockStylePolicy.color(style, design.text)
                view.setTextColor(color); view.setShadowLayer(dp(2).toFloat(), 0f, dp(1).toFloat(), LauncherClockStylePolicy.shadow(color))
            }
        }
        val frame = LauncherClockStylePolicy.frame(style.model, time.currentTextColor)
        if (!editing && appliedClockFrame != frame) {
            desktopClock.background = if (frame.fill == 0 && frame.strokeDp == 0) null else android.graphics.drawable.GradientDrawable().apply {
                setColor(frame.fill); cornerRadius = dp(frame.radiusDp).toFloat()
                if (frame.strokeDp > 0) setStroke(dp(frame.strokeDp), frame.stroke)
            }
            desktopClock.setPadding(dp(4), dp(2), dp(4), dp(2))
            appliedClockFrame = frame
        }
        if (appliedClockSize != config.size) {
            time.setAutoSizeTextTypeUniformWithConfiguration(12, config.size, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
            appliedClockSize = config.size
        }
    }
}
