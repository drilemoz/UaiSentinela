package alsistemas.uaisentinela.launcher

/** Foreground-only scheduling; no wakeup, alarm, service or Android dependency. */
internal object LauncherRefreshPolicy {
    const val BATTERY_MS = 15_000L
    const val DEVICE_MS = 30_000L
    const val UPTIME_MS = 60_000L
    const val PACKAGE_DELAY_MS = 350L

    fun nextDelay(active: Boolean, dashboardClock: Boolean, battery: Boolean,
                  widgetInterval: Long?, wallTime: Long): Long? {
        if (!active) return null
        val minute = if (dashboardClock) 60_000L - Math.floorMod(wallTime, 60_000L) else null
        return listOfNotNull(minute, if (battery) BATTERY_MS else null,
            widgetInterval?.takeIf { it > 0L }).minOrNull()
    }

    fun remaining(last: Long?, now: Long, interval: Long): Long =
        if (due(last, now, interval)) 1L else (interval - (now - requireNotNull(last))).coerceAtLeast(1L)

    fun due(last: Long?, now: Long, interval: Long): Boolean =
        last == null || now < last || now - last >= interval
}
