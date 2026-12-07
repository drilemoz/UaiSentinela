package alsistemas.uaisentinela.meucelular

import android.app.ActivityManager
import android.content.Context
import android.os.StatFs
import android.os.SystemClock

/** Device RAM and internal volume only; process PSS remains a separate metric. */
internal object SharedDeviceResources {
    data class Reading(val availableMemory: Long?, val totalMemory: Long?,
        val availableStorage: Long?, val totalStorage: Long?)

    private val recent = RecentTelemetry<Reading>(2_000L, SystemClock::elapsedRealtime)

    fun snapshot(context: Context): Reading = recent.read {
        val app = context.applicationContext
        val memory = runCatching {
            val manager = app.getSystemService(ActivityManager::class.java) ?: error("Sem serviço")
            val info = ActivityManager.MemoryInfo()
            manager.getMemoryInfo(info)
            check(info.totalMem > 0L && info.availMem in 0L..info.totalMem)
            info.availMem to info.totalMem
        }.getOrNull()
        val storage = runCatching {
            val stat = StatFs(app.filesDir.absolutePath)
            check(stat.totalBytes > 0L && stat.availableBytes in 0L..stat.totalBytes)
            stat.availableBytes to stat.totalBytes
        }.getOrNull()
        Reading(memory?.first, memory?.second, storage?.first, storage?.second)
    }
}
