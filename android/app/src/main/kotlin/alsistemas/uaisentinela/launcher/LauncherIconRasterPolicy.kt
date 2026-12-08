package alsistemas.uaisentinela.launcher

import kotlin.math.roundToInt

/** Physical pixels, independent of resource density and of other launcher surfaces. */
internal object LauncherIconRasterPolicy {
    const val MAX_PIXELS = 512
    const val MAX_DECODE_SIDE = 2048
    fun size(pixels: Int): Int = pixels.coerceIn(1, MAX_PIXELS)
    data class Bounds(val left: Int, val top: Int, val width: Int, val height: Int)
    fun fit(width: Int, height: Int, pixels: Int): Bounds {
        val side = size(pixels)
        val w = width.takeIf { it > 0 } ?: side
        val h = height.takeIf { it > 0 } ?: side
        val factor = side.toDouble() / maxOf(w, h)
        val dw = (w * factor).roundToInt().coerceIn(1, side)
        val dh = (h * factor).roundToInt().coerceIn(1, side)
        return Bounds((side - dw) / 2, (side - dh) / 2, dw, dh)
    }
    // Only subsample oversized originals, never a normal icon. Keep at least the target
    // long edge before the final filtered raster, while bounding decoder allocations.
    fun sampleSize(width: Int, height: Int, pixels: Int): Int {
        val longest = maxOf(width, height).coerceAtLeast(1)
        val target = size(pixels)
        var sample = 1
        while (longest.toLong() > MAX_DECODE_SIDE.toLong() * sample && longest / sample / 2 >= target) sample *= 2
        return sample
    }
}
