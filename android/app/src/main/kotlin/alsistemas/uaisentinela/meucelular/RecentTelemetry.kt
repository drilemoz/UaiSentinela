package alsistemas.uaisentinela.meucelular

/** Process-local, single-value cache. Monotonic age, no stale fallback on failure. */
internal class RecentTelemetry<T : Any>(private val maxAgeMs: Long, private val clock: () -> Long) {
    init { require(maxAgeMs > 0) }
    private data class Entry<T>(val at: Long, val value: T)
    private var entry: Entry<T>? = null

    @Synchronized fun read(force: Boolean = false, load: () -> T): T {
        val now = clock()
        val previous = entry
        if (!force && previous != null && now >= previous.at && now - previous.at < maxAgeMs) {
            return previous.value
        }
        entry = null
        return load().also { entry = Entry(now, it) }
    }

    @Synchronized fun clear() { entry = null }
}
