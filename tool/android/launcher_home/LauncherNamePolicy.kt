package alsistemas.uaisentinela.launcher

internal object LauncherNamePolicy {
    const val MAX_LENGTH = 40
    fun normalize(raw: String?): String? = raw?.filterNot { it.isISOControl() }
        ?.trim()?.take(MAX_LENGTH)?.trim()?.takeIf { it.isNotBlank() }
    fun <T> seed(existing: List<T>, configured: Boolean, candidates: List<T>, limit: Int): List<T> =
        if (configured || existing.isNotEmpty()) existing else candidates.distinct().take(limit.coerceAtLeast(0))
}
