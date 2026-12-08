package alsistemas.uaisentinela.launcher

/** Foreground-only scheduling; no wakeup, alarm, service or Android dependency. */
internal object LauncherRefreshPolicy {
    const val BATTERY_MS = 15_000L
    const val DEVICE_MS = 30_000L
    const val UPTIME_MS = 60_000L
    const val SYNC_STATUS_MS = 60_000L
    const val PACKAGE_DELAY_MS = 350L
    const val CATALOG_FALLBACK_MS = 60_000L
    const val CATALOG_REGISTERED_MS = 300_000L

    fun catalogFresh(loaded: Boolean, dirty: Boolean, registered: Boolean, last: Long, now: Long): Boolean =
        loaded && !dirty && !due(last, now, if (registered) CATALOG_REGISTERED_MS else CATALOG_FALLBACK_MS)

    fun nextDelay(active: Boolean, dashboardClock: Boolean, battery: Boolean,
                  widgetInterval: Long?, wallTime: Long, batteryDelay: Long = BATTERY_MS): Long? {
        if (!active) return null
        val minute = if (dashboardClock) 60_000L - Math.floorMod(wallTime, 60_000L) else null
        return listOfNotNull(minute, if (battery) batteryDelay.coerceIn(1L, BATTERY_MS) else null,
            widgetInterval?.takeIf { it > 0L }).minOrNull()
    }

    fun remaining(last: Long?, now: Long, interval: Long): Long =
        if (due(last, now, interval)) 1L else (interval - (now - requireNotNull(last))).coerceAtLeast(1L)

    fun due(last: Long?, now: Long, interval: Long): Boolean =
        last == null || now < last || now - last >= interval
}
