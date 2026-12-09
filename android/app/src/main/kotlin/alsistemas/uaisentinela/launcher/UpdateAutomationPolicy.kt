package alsistemas.uaisentinela.launcher

/** Pure decisions reused by the scheduled downloader. */
internal object UpdateAutomationPolicy {
    fun networkAllowed(wifiOnly: Boolean, validated: Boolean, notRoaming: Boolean,
        dataSaver: Boolean, metered: Boolean, wifi: Boolean): Boolean =
        validated && notRoaming && !dataSaver && (!wifiOnly || (!metered && wifi))

    fun enoughSpace(available: Long, apk: Long): Boolean =
        apk in 1L..LauncherUpdatePolicy.maxApkBytes && available >= apk + 64L * 1024 * 1024

    /** attempts counts retries, not the initial request; never retry integrity rejection. */
    fun retryAllowed(automatic: Boolean, retryable: Boolean, nextAttempt: Int, elapsed: Long): Boolean =
        automatic && retryable && nextAttempt in 1..3 && elapsed >= 1_800_000L * (1L shl nextAttempt)
}
