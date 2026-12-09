package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.AppDiagnostics
import android.app.Activity
import android.os.Build
import android.os.SystemClock
import android.widget.Toast
import java.util.concurrent.Executors

/** HOME-only automatic notice. Manual update actions use the shared Flutter screen. */
internal class LauncherUpdateCenter(private val activity: Activity) {
    companion object {
        private var lastAutomaticCheck: Long? = null
        private var announcedTag: String? = null
    }
    private val worker = Executors.newSingleThreadExecutor()
    private var closed = false
    private var foreground = false
    private var busy = false

    fun onResume() {
        foreground = true
        val now = SystemClock.elapsedRealtime()
        if (closed || busy || lastAutomaticCheck?.let { now - it < 60_000L } == true) return
        lastAutomaticCheck = now
        busy = true
        worker.execute {
            runCatching { UpdateSchedule.ensureScheduled(activity.applicationContext) }
                .onFailure { AppDiagnostics.launcherFailure("updateSchedule", it) }
            val outcome = runCatching {
                @Suppress("DEPRECATION")
                val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
                val installed = LauncherUpdatePolicy.version("${info.versionName}+${info.longVersionCode}")
                    ?: error("Versão instalada inválida")
                LauncherUpdateClient.check(installed, Build.SUPPORTED_ABIS.toList())
            }
            activity.runOnUiThread {
                if (closed || activity.isDestroyed) return@runOnUiThread
                busy = false
                outcome.onSuccess { release ->
                    if (foreground && release != null && announcedTag != release.tag) {
                        announcedTag = release.tag
                        Toast.makeText(activity, "Atualização disponível: ${release.version.name}", Toast.LENGTH_LONG).show()
                    }
                }.onFailure { AppDiagnostics.launcherFailure("updateCheck", it) }
            }
        }
    }
    fun onPause() { foreground = false }
    fun destroy() { closed = true; foreground = false; worker.shutdown() }
}
