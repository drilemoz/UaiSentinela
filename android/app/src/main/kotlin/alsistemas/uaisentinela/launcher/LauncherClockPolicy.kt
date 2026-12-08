package alsistemas.uaisentinela.launcher

/** Coordinates are normalized against the available travel, not physical pixels. */
internal data class LauncherClockConfig(val x: Int = 500, val y: Int = 0, val size: Int = 64)
internal object LauncherClockPolicy {
    const val MAX_POSITION = 1000
    const val MIN_SIZE = 32
    const val MAX_SIZE = 112
    fun normalize(x: Int, y: Int, size: Int) = LauncherClockConfig(
        x.coerceIn(0, MAX_POSITION), y.coerceIn(0, MAX_POSITION), size.coerceIn(MIN_SIZE, MAX_SIZE))
    fun scaledSize(initial: Int, factor: Float): Int =
        if (!factor.isFinite() || factor <= 0f) initial.coerceIn(MIN_SIZE, MAX_SIZE)
        else (initial.coerceIn(MIN_SIZE, MAX_SIZE) * factor).coerceIn(MIN_SIZE.toFloat(), MAX_SIZE.toFloat()).let { kotlin.math.round(it).toInt() }
    fun move(config: LauncherClockConfig, dx: Float, dy: Float, width: Int, height: Int, bounds: Bounds): LauncherClockConfig =
        config.copy(x = position(bounds.left + dx, width - bounds.width, config.x),
            y = position(bounds.top + dy, height - bounds.height, config.y))
    fun requestedWidthDp(config: LauncherClockConfig) = maxOf(170, config.size * 4)
    fun requestedHeightDp(config: LauncherClockConfig) = config.size + 40
    data class Bounds(val left: Int, val top: Int, val width: Int, val height: Int)
    data class Layout(val clock: Bounds, val grid: Bounds)
    fun layout(width: Int, height: Int, clockWidth: Int, clockHeight: Int, config: LauncherClockConfig): Layout {
        val w = width.coerceAtLeast(0); val h = height.coerceAtLeast(0)
        val cw = clockWidth.coerceIn(0, w); val ch = clockHeight.coerceIn(0, h / 2)
        val c = normalize(config.x, config.y, config.size)
        val left = ((w - cw).toLong() * c.x / MAX_POSITION).toInt()
        val top = ((h - ch).toLong() * c.y / MAX_POSITION).toInt()
        val below = h - top - ch
        // The grid stays contiguous and scrollable, and never covers the clock.
        val grid = if (below >= top) Bounds(0, top + ch, w, below) else Bounds(0, 0, w, top)
        return Layout(Bounds(left, top, cw, ch), grid)
    }
    fun position(offset: Float, travel: Int, fallback: Int): Int =
        if (travel <= 0 || !offset.isFinite()) fallback.coerceIn(0, MAX_POSITION)
        else ((offset / travel).coerceIn(0f, 1f) * MAX_POSITION).toInt()
}

/** Immutable gesture baseline, reset on pointer changes to avoid jumps. No persistence. */
internal class LauncherClockEditGesture(private val config: LauncherClockConfig,
    private val width: Int, private val height: Int, private val bounds: LauncherClockPolicy.Bounds,
    private val startX: Float, private val startY: Float, private val startSpan: Float) {
    fun move(x: Float, y: Float): LauncherClockConfig {
        val moved = LauncherClockPolicy.move(config, x - startX, y - startY, width, height, bounds)
        return moved.copy(x = if (x == startX) config.x else moved.x, y = if (y == startY) config.y else moved.y)
    }
    fun resize(span: Float) = if (startSpan > 0f && startSpan.isFinite())
        config.copy(size = LauncherClockPolicy.scaledSize(config.size, span / startSpan)) else config
}
