package alsistemas.uaisentinela.launcher

import android.content.Context
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
import android.widget.FrameLayout

/** Dedicated HOME surface. The dock, page bar and widget host stay outside it. */
internal class LauncherClockSurface(context: Context) : FrameLayout(context) {
    lateinit var apps: View
    lateinit var clock: View
    lateinit var empty: View
    var widgets: View? = null
    private var config = LauncherClockConfig()
    private var showDate = true
    private var geometry = LauncherClockPolicy.layout(0, 0, 0, 0, config)
    private var editBar: View? = null
    private var onEdit: ((LauncherClockConfig) -> Unit)? = null
    private var gesture: LauncherClockEditGesture? = null
    private var tracking = false
    private var oldAccessibility = emptyList<Int>()
    fun setEditor(bar: View?, change: ((LauncherClockConfig) -> Unit)?) {
        editBar?.let { removeView(it) }
        if (onEdit != null) (listOf(apps, clock, empty) + listOfNotNull(widgets)).forEachIndexed { i, v -> v.importantForAccessibility = oldAccessibility[i] }
        editBar = bar; onEdit = change; tracking = false; gesture = null
        parent?.requestDisallowInterceptTouchEvent(false)
        if (bar != null && change != null) {
            oldAccessibility = (listOf(apps, clock, empty) + listOfNotNull(widgets)).map { it.importantForAccessibility }
            (listOf(apps, clock, empty) + listOfNotNull(widgets)).forEach { it.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS }
            addView(bar, LayoutParams(-1, -2))
        }
        requestLayout(); invalidate()
    }
    fun clockBounds(next: LauncherClockConfig, dateVisible: Boolean = showDate): LauncherClockPolicy.Bounds = LauncherClockPolicy.layout(width, height,
        LauncherDesign.dp(context, LauncherClockPolicy.requestedWidthDp(next)),
        LauncherDesign.dp(context, LauncherClockPolicy.requestedHeightDp(next, dateVisible)), next).clock
    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        if (onEdit == null) return super.onInterceptTouchEvent(event)
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            val bar = editBar
            return bar == null || event.x < bar.left || event.x >= bar.right || event.y < bar.top || event.y >= bar.bottom
        }
        return false
    }
    private fun rebase(event: MotionEvent, skip: Int = -1) {
        val indices = (0 until event.pointerCount).filter { it != skip }
        if (indices.isEmpty() || indices.size > 2) { gesture = null; return }
        val a = indices[0]; val b = indices.getOrNull(1)
        gesture = LauncherClockEditGesture(config, width, height, clockBounds(config), event.getX(a), event.getY(a),
            if (b == null) 0f else hypot(event.getX(b)-event.getX(a), event.getY(b)-event.getY(a)))
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val change = onEdit ?: return super.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val c = clockBounds(config)
                tracking = event.x >= c.left && event.x < c.left + c.width && event.y >= c.top && event.y < c.top + c.height
                if (tracking) rebase(event)
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_POINTER_DOWN -> if (tracking) rebase(event)
            MotionEvent.ACTION_POINTER_UP -> if (tracking) rebase(event, event.actionIndex)
            MotionEvent.ACTION_MOVE -> if (tracking) {
                val next = gesture?.let { g ->
                    if (event.pointerCount == 1) g.move(event.x, event.y)
                    else if (event.pointerCount == 2) g.resize(hypot(event.getX(1)-event.getX(0), event.getY(1)-event.getY(0)))
                    else config
                }
                if (next != null && next != config) { configure(next, showDate); change(next) }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                tracking = false; gesture = null; parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        return true
    }
    fun configure(next: LauncherClockConfig, dateVisible: Boolean = true) {
        if (config == next && showDate == dateVisible) return
        config = next; showDate = dateVisible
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
        val clockHeight = if (visible) minOf(h / 2, dp(LauncherClockPolicy.requestedHeightDp(config, showDate))) else 0
        geometry = if (visible) LauncherClockPolicy.layout(w, h, clockWidth, clockHeight, config)
        else LauncherClockPolicy.Layout(LauncherClockPolicy.Bounds(0, 0, 0, 0), LauncherClockPolicy.Bounds(0, 0, w, h))
        fun exact(n: Int) = View.MeasureSpec.makeMeasureSpec(n, View.MeasureSpec.EXACTLY)
        val g = geometry.grid; val c = geometry.clock
        apps.measure(exact(g.width), exact(g.height))
        widgets?.measure(exact(g.width), exact(g.height))
        if (visible) clock.measure(exact(c.width), exact(c.height))
        if (empty.visibility != View.GONE) empty.measure(exact(g.width), View.MeasureSpec.makeMeasureSpec(g.height, View.MeasureSpec.AT_MOST))
        editBar?.measure(exact(w), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.AT_MOST))
    }
    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        if (!::apps.isInitialized || !::clock.isInitialized || !::empty.isInitialized) return
        val g = geometry.grid; val c = geometry.clock
        apps.layout(g.left, g.top, g.left + g.width, g.top + g.height)
        widgets?.layout(g.left, g.top, g.left + g.width, g.top + g.height)
        if (clock.visibility != View.GONE) clock.layout(c.left, c.top, c.left + c.width, c.top + c.height)
        editBar?.let { bar ->
            // Overlay does not change the measured workspace or the saved clock geometry.
            val y = if (c.top >= height - c.top - c.height) 0 else (height - bar.measuredHeight).coerceAtLeast(0)
            bar.layout(0, y, width, y + bar.measuredHeight)
        }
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
