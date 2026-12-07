package alsistemas.uaisentinela.launcher

import java.text.Normalizer
import java.util.Locale

/** Índice local; mantém a ordem do catálogo e não consulta a rede. */
internal object LauncherDrawerPolicy {
    private val marks = Regex("\\p{M}+")
    private val whitespace = Regex("\\s+")
    fun normalize(value: String): String = marks.replace(
        Normalizer.normalize(value, Normalizer.Form.NFD), ""
    ).lowercase(Locale.ROOT).trim()

    data class Entry<T>(val value: T, val searchable: String)

    fun <T> index(values: List<T>, label: (T) -> String, packageName: (T) -> String): List<Entry<T>> =
        values.map { Entry(it, normalize(label(it)) + " " + normalize(packageName(it))) }

    fun <T> filter(entries: List<Entry<T>>, query: String): List<T> {
        val tokens = normalize(query).split(whitespace).filter { it.isNotEmpty() }
        return entries.asSequence().filter { entry -> tokens.all { entry.searchable.contains(it) } }
            .map { it.value }.toList()
    }

    /** One result per catalog/query; page changes reuse it without scanning the catalog. */
    class ResultCache<T> {
        private var catalog: List<Entry<T>>? = null
        private var key: String? = null
        private var result = emptyList<T>()

        fun get(entries: List<Entry<T>>, query: String, compute: () -> List<T>): List<T> {
            val normalized = normalize(query)
            if (catalog !== entries || key != normalized) {
                val next = compute()
                catalog = entries
                key = normalized
                result = next
            }
            return result
        }

        fun clear() {
            catalog = null
            key = null
            result = emptyList()
        }
    }

    /** Slice only the requested page instead of copying the entire remaining catalog. */
    fun <T> page(values: List<T>, index: Int, size: Int): List<T> {
        val capacity = size.coerceAtLeast(1)
        val start = (index.coerceAtLeast(0).toLong() * capacity).coerceAtMost(values.size.toLong()).toInt()
        val end = minOf(values.size.toLong(), start.toLong() + capacity).toInt()
        return values.subList(start, end)
    }

    fun section(label: String): String {
        val first = normalize(label).firstOrNull() ?: return "#"
        return if (first in 'a'..'z') first.uppercaseChar().toString() else "#"
    }

    fun sections(labels: List<String>): Map<String, Int> {
        val result = linkedMapOf<String, Int>()
        labels.forEachIndexed { index, label -> result.putIfAbsent(section(label), index) }
        return result
    }
}
