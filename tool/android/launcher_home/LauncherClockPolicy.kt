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
    fun requestedHeightDp(config: LauncherClockConfig, showDate: Boolean = true) = config.size + if (showDate) 40 else 12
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

/** Appearance is independent of position, visibility and gesture persistence. */
internal data class LauncherClockStyle(val font: String = "light", val color: String = "auto",
    val format: String = "system", val seconds: Boolean = false, val date: String = "long", val model: String = "classic")
internal object LauncherClockStylePolicy {
    val fonts = listOf("light", "regular", "bold", "serif", "mono", "condensed", "medium", "casual")
    val colors = listOf("auto", "white", "black", "gold", "cyan", "green")
    val formats = listOf("system", "24", "12")
    val dates = listOf("long", "short", "numeric", "hidden")
    val models = listOf("classic", "glass", "outline", "capsule", "retro", "card", "minimal")
    val modelLabels = listOf("Clássico", "Vidro", "Contorno", "Cápsula", "Retrô", "Cartão", "Minimalista")
    data class Frame(val fill: Int, val stroke: Int, val strokeDp: Int, val radiusDp: Int)
    /** Frames contrast with the actual foreground, including custom text colors. */
    fun frame(model: String, foreground: Int): Frame {
        val opposite = shadow(foreground) and 0x00FFFFFF
        fun shade(alpha: Int) = (alpha shl 24) or opposite
        return when (model) {
            "glass" -> Frame(shade(72), (0x55 shl 24) or (foreground and 0xFFFFFF), 1, 22)
            "outline" -> Frame(0, foreground, 2, 16)
            "capsule" -> Frame(shade(210), 0, 0, 100)
            "retro" -> Frame(shade(235), foreground, 2, 3)
            "card" -> Frame(shade(255), 0, 0, 12)
            else -> Frame(0, 0, 0, 0)
        }
    }
    val keys = setOf("clock_model", "clock_font", "clock_color", "clock_format", "clock_seconds", "clock_date")
    fun valid(key: String, value: Any): Boolean = when(key) {
        "clock_model" -> value in models
        "clock_font" -> value in fonts
        "clock_color" -> value in colors
        "clock_format" -> value in formats
        "clock_seconds" -> value is Boolean
        "clock_date" -> value in dates
        else -> false
    }
    fun normalize(s: LauncherClockStyle) = LauncherClockStyle(
        s.font.takeIf { it in fonts } ?: "light", s.color.takeIf { it in colors } ?: "auto",
        s.format.takeIf { it in formats } ?: "system", s.seconds,
        s.date.takeIf { it in dates } ?: "long", s.model.takeIf { it in models } ?: "classic")
    fun timePattern(s: LauncherClockStyle, system24: Boolean): String {
        val use24 = s.format == "24" || (s.format != "12" && system24)
        val separator = if (s.model == "minimal") "." else ":"
        return (if (use24) "HH" else "h") + separator + "mm" + (if (s.seconds) separator + "ss" else "") + (if (use24) "" else " a")
    }
    fun datePattern(s: LauncherClockStyle): String = when(s.date) {
        "short" -> "EEE, d MMM"; "numeric" -> "dd/MM/yyyy"; "hidden" -> ""; else -> "EEEE, d 'de' MMMM"
    }
    fun color(s: LauncherClockStyle, fallback: Int): Int = when(s.color) {
        "white" -> 0xFFFFFFFF.toInt(); "black" -> 0xFF000000.toInt(); "gold" -> 0xFFFFD166.toInt()
        "cyan" -> 0xFF80DEEA.toInt(); "green" -> 0xFF86EFAC.toInt(); else -> fallback
    }
    fun shadow(color: Int): Int {
        val luminance = 299 * ((color ushr 16) and 255) + 587 * ((color ushr 8) and 255) + 114 * (color and 255)
        return if (luminance < 128000) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
    }
}
