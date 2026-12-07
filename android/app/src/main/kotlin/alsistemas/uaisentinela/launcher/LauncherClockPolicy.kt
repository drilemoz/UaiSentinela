package alsistemas.uaisentinela.launcher

/** Coordinates are normalized against the available travel, not physical pixels. */
internal data class LauncherClockConfig(val x: Int = 500, val y: Int = 0, val size: Int = 64)
internal object LauncherClockPolicy {
    const val MAX_POSITION = 1000
    const val MIN_SIZE = 32
    const val MAX_SIZE = 88
    fun normalize(x: Int, y: Int, size: Int) = LauncherClockConfig(
        x.coerceIn(0, MAX_POSITION), y.coerceIn(0, MAX_POSITION), size.coerceIn(MIN_SIZE, MAX_SIZE))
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
