package alsistemas.uaisentinela.launcher

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

internal fun clockTypeface(font: String): Typeface = when(font) {
    "regular" -> Typeface.DEFAULT
    "bold" -> Typeface.DEFAULT_BOLD
    "serif" -> Typeface.SERIF
    "mono" -> Typeface.MONOSPACE
    "condensed" -> Typeface.create("sans-serif-condensed", Typeface.NORMAL)
    "medium" -> Typeface.create("sans-serif-medium", Typeface.NORMAL)
    "casual" -> Typeface.create("casual", Typeface.NORMAL)
    else -> Typeface.create("sans-serif-light", Typeface.NORMAL)
}

/** Scaled representation of the same workspace geometry. Only emits draft settings. */
internal class LauncherClockPreview(
    context: Context, private val design: LauncherDesign,
    private val sourceWidth: Int, private val sourceHeight: Int,
    initial: LauncherClockConfig, initialStyle: LauncherClockStyle = LauncherClockStyle(), private val editable: Boolean = true, private val onChange: (LauncherClockConfig) -> Unit
) : View(context) {
    private var config = initial
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var active = false
    private var pinched = false
    private var startX = 0f
    private var startY = 0f
    private var startSpan = 0f
    private var startConfig = initial
    private var startBounds = LauncherClockPolicy.Bounds(0, 0, 0, 0)
    private val w: Int get() = sourceWidth.takeIf { it > 0 } ?: LauncherDesign.dp(context, 360)
    private val h: Int get() = sourceHeight.takeIf { it > 0 } ?: LauncherDesign.dp(context, 640)
    private val scale: Float get() = minOf(width.toFloat() / w, height.toFloat() / h).coerceAtLeast(0.001f)
    private val ox: Float get() = (width - w * scale) / 2f
    private val oy: Float get() = (height - h * scale) / 2f
    private var style = initialStyle
    private val tick = Runnable { if (isShown && windowVisibility == VISIBLE) invalidate() }
    override fun onDetachedFromWindow() { removeCallbacks(tick); super.onDetachedFromWindow() }
    fun configureStyle(next: LauncherClockStyle) { style = next; invalidate() }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); invalidate() }
    override fun onWindowVisibilityChanged(visibility: Int) { super.onWindowVisibilityChanged(visibility); if (visibility == VISIBLE) invalidate() }

    init { contentDescription = if (editable) "Prévia da posição e tamanho do relógio. Use os controles abaixo como alternativa." else "Prévia da aparência do relógio" }
    fun configure(next: LauncherClockConfig) { config = next; invalidate() }
    private fun layout() = LauncherClockPolicy.layout(w, h,
        LauncherDesign.dp(context, LauncherClockPolicy.requestedWidthDp(config)),
        LauncherDesign.dp(context, LauncherClockPolicy.requestedHeightDp(config, style.date != "hidden")), config)
    private fun emit(next: LauncherClockConfig) { if (next != config) { configure(next); onChange(next) } }
    private fun rect(b: LauncherClockPolicy.Bounds) = RectF(b.left.toFloat(), b.top.toFloat(), (b.left + b.width).toFloat(), (b.top + b.height).toFloat())
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val saved = canvas.save()
        canvas.translate(ox, oy); canvas.scale(scale, scale)
        val dp = LauncherDesign.dp(context, 1).toFloat().coerceAtLeast(1f)
        val (c, g) = layout()
        paint.style = Paint.Style.FILL; paint.color = design.surface
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), 12*dp, 12*dp, paint)
        paint.color = design.muted; paint.alpha = 35
        canvas.drawRoundRect(rect(g), 8*dp, 8*dp, paint); paint.alpha = 255
        paint.color = design.primary; paint.style = Paint.Style.STROKE; paint.strokeWidth = 2*dp
        canvas.drawRoundRect(rect(c), 8*dp, 8*dp, paint); paint.style = Paint.Style.FILL
        if (c.width > 0 && c.height > 0) {
            val clip = canvas.save(); canvas.clipRect(rect(c))
            val frame = LauncherClockStylePolicy.frame(style.model, LauncherClockStylePolicy.color(style, design.text))
            val frameRect = rect(c).apply { inset(dp, dp) }
            paint.color = frame.fill
            canvas.drawRoundRect(frameRect, frame.radiusDp*dp, frame.radiusDp*dp, paint)
            if (frame.strokeDp > 0) {
                paint.style = Paint.Style.STROKE; paint.strokeWidth = frame.strokeDp*dp; paint.color = frame.stroke
                canvas.drawRoundRect(frameRect, frame.radiusDp*dp, frame.radiusDp*dp, paint)
                paint.style = Paint.Style.FILL
            }
            val now = java.util.Date()
            val time = android.text.format.DateFormat.format(LauncherClockStylePolicy.timePattern(style, android.text.format.DateFormat.is24HourFormat(context)), now).toString()
            val date = android.text.format.DateFormat.format(LauncherClockStylePolicy.datePattern(style), now).toString()
            paint.color = LauncherClockStylePolicy.color(style, design.text); paint.textAlign = Paint.Align.CENTER
            paint.setShadowLayer(dp, 0f, dp, LauncherClockStylePolicy.shadow(paint.color))
            paint.typeface = clockTypeface(style.font)
            paint.textSize = minOf(config.size * resources.displayMetrics.scaledDensity, c.height * (if (style.date == "hidden") .80f else .60f))
            if (paint.measureText(time) > c.width * .92f) paint.textSize *= c.width * .92f / paint.measureText(time)
            val cx = c.left + c.width / 2f
            canvas.drawText(time, cx, if (style.date == "hidden") c.top + (c.height - paint.ascent() - paint.descent()) / 2f else c.top + c.height * .65f, paint)
            paint.typeface = Typeface.DEFAULT; paint.textSize = minOf(16 * resources.displayMetrics.scaledDensity, c.height * .18f)
            if (paint.measureText(date) > c.width * .94f) paint.textSize *= c.width * .94f / paint.measureText(date)
            if (style.date != "hidden") canvas.drawText(date, cx, c.top + c.height * .88f, paint)
            paint.clearShadowLayer()
            canvas.restoreToCount(clip)
        }
        canvas.restoreToCount(saved)
        removeCallbacks(tick)
        if (isShown && windowVisibility == VISIBLE) {
            val interval = if (style.seconds) 1000L else 60000L
            postDelayed(tick, interval - System.currentTimeMillis() % interval)
        }
    }
    private fun span(event: MotionEvent): Float = if (event.pointerCount == 2)
        hypot(event.getX(1) - event.getX(0), event.getY(1) - event.getY(0)) else 0f
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!editable) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val b = layout().clock
                if (!rect(b).contains((event.x - ox) / scale, (event.y - oy) / scale)) return false
                active = true; pinched = false; startSpan = 0f; startX = event.x; startY = event.y
                startConfig = config; startBounds = b
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_POINTER_DOWN -> if (active) {
                pinched = true; startSpan = span(event); startConfig = config
            }
            MotionEvent.ACTION_MOVE -> if (active) {
                if (pinched) {
                    val distance = span(event)
                    if (startSpan > 0f && distance > 0f) emit(startConfig.copy(size = LauncherClockPolicy.scaledSize(startConfig.size, distance / startSpan)))
                } else emit(LauncherClockPolicy.move(startConfig, (event.x - startX) / scale, (event.y - startY) / scale, w, h, startBounds))
            }
            MotionEvent.ACTION_POINTER_UP -> { startSpan = 0f }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                active = false; parent?.requestDisallowInterceptTouchEvent(false)
                if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
            }
        }
        return true
    }
    override fun performClick(): Boolean { super.performClick(); return true }
}
