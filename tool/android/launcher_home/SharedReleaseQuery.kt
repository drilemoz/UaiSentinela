package alsistemas.uaisentinela.launcher

/** Process-local single-flight release response, including a short failure cooldown. */
internal class SharedReleaseQuery(private val now: () -> Long, private val fetch: () -> String) {
    private var completedAt: Long? = null
    private var cached: Result<String>? = null

    @Synchronized fun query(force: Boolean, requestedAt: Long): String {
        val completed = completedAt
        val age = completed?.let { now() - it }
        // Automatic requests share a minute of results. Manual refresh bypasses it,
        // except when a concurrent query completed after this request began.
        if (completed != null && age != null && age >= 0 &&
            ((!force && age < 60_000L) || requestedAt <= completed)) {
            cached?.let { return it.getOrThrow() }
        }
        val result = try { Result.success(fetch()) } catch (error: Exception) { Result.failure(error) }
        cached = result
        completedAt = now()
        return result.getOrThrow()
    }
}
