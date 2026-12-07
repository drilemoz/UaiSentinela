package alsistemas.uaisentinela.launcher

import android.content.Context
import android.view.View
import android.widget.FrameLayout

/** Dedicated HOME surface. The dock, page bar and widget host stay outside it. */
internal class LauncherClockSurface(context: Context) : FrameLayout(context) {
    lateinit var apps: View
    lateinit var clock: View
    lateinit var empty: View
    private var config = LauncherClockConfig()
    private var geometry = LauncherClockPolicy.layout(0, 0, 0, 0, config)
    fun configure(next: LauncherClockConfig) {
        if (config == next) return
        config = next
        requestLayout()
    }
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = View.MeasureSpec.getSize(widthMeasureSpec)
        val h = View.MeasureSpec.getSize(heightMeasureSpec)
        setMeasuredDimension(w, h)
        if (!::apps.isInitialized || !::clock.isInitialized || !::empty.isInitialized) return
        val visible = clock.visibility != View.GONE
        val dp = { value: Int -> LauncherDesign.dp(context, value) }
        val requestedWidth = dp(LauncherClockPolicy.requestedWidthDp(config))
        val clockWidth = if (visible) minOf(w, requestedWidth) else 0
        val clockHeight = if (visible) minOf(h / 2, dp(LauncherClockPolicy.requestedHeightDp(config))) else 0
        geometry = if (visible) LauncherClockPolicy.layout(w, h, clockWidth, clockHeight, config)
        else LauncherClockPolicy.Layout(LauncherClockPolicy.Bounds(0, 0, 0, 0), LauncherClockPolicy.Bounds(0, 0, w, h))
        fun exact(n: Int) = View.MeasureSpec.makeMeasureSpec(n, View.MeasureSpec.EXACTLY)
        val g = geometry.grid; val c = geometry.clock
        apps.measure(exact(g.width), exact(g.height))
        if (visible) clock.measure(exact(c.width), exact(c.height))
        if (empty.visibility != View.GONE) empty.measure(exact(g.width), View.MeasureSpec.makeMeasureSpec(g.height, View.MeasureSpec.AT_MOST))
    }
    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        if (!::apps.isInitialized || !::clock.isInitialized || !::empty.isInitialized) return
        val g = geometry.grid; val c = geometry.clock
        apps.layout(g.left, g.top, g.left + g.width, g.top + g.height)
        if (clock.visibility != View.GONE) clock.layout(c.left, c.top, c.left + c.width, c.top + c.height)
        if (empty.visibility != View.GONE) {
            val y = g.top + (g.height - empty.measuredHeight).coerceAtLeast(0) / 2
            empty.layout(g.left, y, g.left + g.width, y + empty.measuredHeight)
        }
    }
    fun drop(x: Float, y: Float): LauncherClockConfig {
        val c = geometry.clock
        return config.copy(x = LauncherClockPolicy.position(x - c.width / 2f, width - c.width, config.x),
            y = LauncherClockPolicy.position(y - c.height / 2f, height - c.height, config.y))
    }
}
