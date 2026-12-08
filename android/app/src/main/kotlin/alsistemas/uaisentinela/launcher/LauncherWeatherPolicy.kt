package alsistemas.uaisentinela.launcher

/** Foreground-only refresh and presentation policy; timestamps are wall-clock milliseconds. */
internal object LauncherWeatherPolicy {
    const val HOUR = 3_600_000L
    const val RETRY = 600_000L
    // Network retry uses monotonic time, independently of wall-clock cache timestamps.
    fun retryDue(lastAttempt: Long?, elapsed: Long): Boolean =
        lastAttempt == null || elapsed < lastAttempt || elapsed - lastAttempt >= RETRY
    fun due(updated: Long, now: Long, saving: Boolean): Boolean =
        updated <= 0 || now < updated || now - updated >= HOUR * if (saving) 2 else 1
    fun stale(updated: Long, now: Long): Boolean = updated <= 0 || now < updated || now - updated >= HOUR
    fun usable(updated: Long, now: Long): Boolean = updated > 0 && now >= updated && now - updated <= 48 * HOUR
    fun description(code: Int): String = when (code) {
        0 -> "Céu limpo"; 1 -> "Poucas nuvens"; 2 -> "Parcialmente nublado"; 3 -> "Nublado"
        45, 48 -> "Neblina"; 51, 53, 55, 56, 57 -> "Garoa"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Chuva"
        71, 73, 75, 77, 85, 86 -> "Neve"; 95, 96, 99 -> "Trovoadas"
        else -> "Condição indisponível"
    }
    fun condition(code: Int): String = when (code) {
        0 -> "☀"; 1, 2 -> "⛅"; 3, 45, 48 -> "☁"
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> "☂"
        71, 73, 75, 77, 85, 86 -> "❄"; 95, 96, 99 -> "⚡"; else -> ""
    }
}
