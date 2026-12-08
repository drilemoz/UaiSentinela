package alsistemas.uaisentinela.launcher

/** Foreground-only refresh and presentation policy; timestamps are wall-clock milliseconds. */
internal object LauncherWeatherPolicy {
    const val HOUR = 3_600_000L
    const val RETRY = 600_000L
    fun due(updated: Long, now: Long, saving: Boolean): Boolean =
        updated <= 0 || now < updated || now - updated >= HOUR * if (saving) 2 else 1
    fun stale(updated: Long, now: Long): Boolean = updated <= 0 || now < updated || now - updated > 45 * 60_000L
    fun condition(code: Int): String = when (code) {
        0 -> "☀"; 1, 2 -> "⛅"; 3, 45, 48 -> "☁"
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> "☂"
        71, 73, 75, 77, 85, 86 -> "❄"; 95, 96, 99 -> "⚡"; else -> ""
    }
}
