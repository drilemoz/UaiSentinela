package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.UaiSentinelaUpdateInstaller
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.util.concurrent.atomic.AtomicBoolean

/** One persisted periodic check; no service loop and no second download manager. */
internal object UpdateSchedule {
    private const val jobId = 58101
    private const val channel = "sentinela_update_ready"
    private fun prefs(context: Context) = context.getSharedPreferences("sentinela_update_preferences", Context.MODE_PRIVATE)
    fun enabled(context: Context) = prefs(context).getBoolean("enabled", false)
    fun wifiOnly(context: Context) = prefs(context).getBoolean("wifiOnly", true)
    fun preferences(context: Context): Map<String, Boolean> = mapOf("enabled" to enabled(context), "wifiOnly" to wifiOnly(context))
    @Synchronized fun configure(context: Context, enabled: Boolean, wifiOnly: Boolean): Map<String, Boolean> {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: error("Agendamento indisponível")
        if (enabled) {
            val job = JobInfo.Builder(jobId, ComponentName(context, UpdateCheckJob::class.java))
                .setPersisted(true).setPeriodic(60 * 60 * 1000L)
                .setRequiredNetworkType(if (wifiOnly) JobInfo.NETWORK_TYPE_UNMETERED else JobInfo.NETWORK_TYPE_ANY)
                .setRequiresStorageNotLow(true).setRequiresBatteryNotLow(true)
                .build()
            check(scheduler.schedule(job) == JobScheduler.RESULT_SUCCESS) { "Não foi possível agendar atualizações" }
        } else scheduler.cancel(jobId)
        val edit = prefs(context).edit().putBoolean("enabled", enabled).putBoolean("wifiOnly", wifiOnly)
        if (enabled && !UpdateSchedule.enabled(context)) edit.remove("suppressedBuild")
        check(edit.commit()) { "Não foi possível salvar preferências" }
        return preferences(context)
    }
    /** Reconcile if Android removed the persisted schedule (e.g. package replacement). */
    @Synchronized fun ensureScheduled(context: Context) {
        if (!enabled(context)) return
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        if (scheduler.getPendingJob(jobId) == null) configure(context, true, wifiOnly(context))
    }
    fun suppress(context: Context, build: Long) {
        prefs(context).edit().putLong("suppressedBuild", build).remove("notifiedBuild").apply()
        context.getSystemService(NotificationManager::class.java)?.cancel(jobId)
    }
    fun isSuppressed(context: Context, build: Long) = prefs(context).getLong("suppressedBuild", -1L) == build
    fun networkAllowed(context: Context): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val capabilities = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return UpdateAutomationPolicy.networkAllowed(wifiOnly(context),
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_ROAMING),
            cm.restrictBackgroundStatus == ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED,
            cm.isActiveNetworkMetered, capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))
    }
    fun notifyReady(context: Context, build: Long) {
        if (prefs(context).getLong("notifiedBuild", -1L) == build) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (!manager.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        manager.createNotificationChannel(NotificationChannel(channel, "Atualizações do Sentinela", NotificationManager.IMPORTANCE_DEFAULT))
        manager.notify(jobId, Notification.Builder(context, channel)
            .setSmallIcon(android.R.drawable.stat_sys_download_done).setContentTitle("Uai Sentinela: APK verificado")
            .setContentText("Build $build pronto. Abra Atualizações para instalar.").setAutoCancel(true).build())
        prefs(context).edit().putLong("notifiedBuild", build).apply()
    }
}

class UpdateCheckJob : JobService() {
    private var active: AtomicBoolean? = null
    override fun onStartJob(params: JobParameters): Boolean {
        val token = AtomicBoolean(true)
        active = token
        UaiSentinelaUpdateInstaller.scheduledCheck(applicationContext, token::get) { success ->
            Handler(Looper.getMainLooper()).post {
                if (token.compareAndSet(true, false)) jobFinished(params, !success)
            }
        }
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean {
        active?.set(false)
        return UpdateSchedule.enabled(applicationContext)
    }
}
