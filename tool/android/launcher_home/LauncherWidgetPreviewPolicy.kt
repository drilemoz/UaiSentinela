package alsistemas.uaisentinela.launcher

import kotlin.math.roundToInt

/** Bounded raster dimensions, independent of Android resource density. */
internal object LauncherWidgetPreviewPolicy {
    const val MAX_PIXELS = 256
    const val CACHE_BYTES = 2 * 1024 * 1024
    const val QUEUE_LIMIT = 24
    data class Size(val width: Int, val height: Int)

    fun fit(width: Int, height: Int, limit: Int = MAX_PIXELS): Size {
        val bound = limit.coerceIn(1, MAX_PIXELS)
        if (width <= 0 || height <= 0) return Size(bound, bound)
        val scale = bound.toDouble() / maxOf(width, height)
        return Size((width * scale).roundToInt().coerceIn(1, bound),
            (height * scale).roundToInt().coerceIn(1, bound))
    }
    fun label(value: String?): String = value.orEmpty().trim().ifBlank { "Widget" }
}
