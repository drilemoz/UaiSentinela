package alsistemas.uaisentinela.launcher

import kotlin.math.roundToInt

/** Presentation only, using the existing shared device reader. */
internal data class LauncherResourceReading(val available: Long?, val total: Long?) {
    val usedPercent: Int? get() {
        val free = available ?: return null
        val capacity = total ?: return null
        if (capacity <= 0L || free !in 0L..capacity) return null
        return ((capacity - free).toDouble() / capacity.toDouble() * 100.0).roundToInt().coerceIn(0, 100)
    }

    fun summary(label: String, size: (Long) -> String): String {
        val percent = usedPercent ?: return "$label: indisponível"
        return "$label: $percent% em uso · ${size(requireNotNull(available))} livres / ${size(requireNotNull(total))}"
    }
}
