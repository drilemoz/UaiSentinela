package alsistemas.uaisentinela.meucelular

import android.app.*
import android.content.Intent
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import alsistemas.uaisentinela.MainActivity
import alsistemas.uaisentinela.AppDiagnostics
import alsistemas.uaisentinela.R
import java.util.Locale

/** User-started, visible, local-only monitor. Persistent opt-in for continuous monitoring only; no boot receiver or forced restart. */
class BatteryWatchService : Service() {
    companion object {
        const val STOP = "alsistemas.uaisentinela.BATTERY_WATCH_STOP"
        private const val START = "alsistemas.uaisentinela.BATTERY_WATCH_START"
        private const val PREFS = "my_phone_watch_state"
        private const val CHANNEL = "my_phone_watch"
        private const val ALERTS = "my_phone_alerts"
        private const val ID = 39310
        private const val ALERT_ID = 39311
        @Volatile var activeTestId: String? = null
            private set
        @Volatile var active = false
            private set
        private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        fun requested(context: Context) = prefs(context).getBoolean("requested", false)
        private fun setRequested(context: Context, value: Boolean) = prefs(context).edit().putBoolean("requested", value).commit()
        private fun visible(context: Context): Boolean {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return false
            return nm.areNotificationsEnabled() && nm.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
        }
        fun status(context: Context): Map<String, Any> = mapOf(
            "active" to (active && activeTestId == null), "testActive" to (activeTestId != null),
            "requested" to requested(context), "notifications" to visible(context),
            "restricted" to (Build.VERSION.SDK_INT >= 28 && context.getSystemService(ActivityManager::class.java)?.isBackgroundRestricted == true),
            "batteryExempt" to (context.getSystemService(android.os.PowerManager::class.java)?.isIgnoringBatteryOptimizations(context.packageName) == true)
        )
        /** Call only from an explicit action in a visible Activity. */
        fun requestStart(context: Context): Boolean {
            if (activeTestId != null || !visible(context)) return false
            if (active) return true
            if (!setRequested(context, true)) return false
            return try {
                context.startForegroundService(Intent(context, BatteryWatchService::class.java).setAction(START))
                true
            } catch (_: Exception) {
                setRequested(context, false)
                AppDiagnostics.event("battery-watch", "start-rejected")
                false
            }
        }
        fun requestStop(context: Context): Boolean {
            val saved = setRequested(context, false)
            return try {
                val intent = Intent(context, BatteryWatchService::class.java)
                if (active) context.startService(intent.setAction(STOP)) else context.stopService(intent)
                saved
            } catch (_: Exception) { context.stopService(Intent(context, BatteryWatchService::class.java)); false }
        }
    }
    private val handler = Handler(Looper.getMainLooper())
    private val policy = BatteryAlertPolicy()
    private val statusIcon = BatteryStatusIcon()
    private var continuous = false
    private var testKind: String? = null
    private var testDeadline = 0L
    private var testFirst = true
    private var endReason = "Interrompido: serviço encerrado"
    private var logError = false
    private val manager get() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val tick = object : Runnable {
        override fun run() {
            if (!active) return
            if (!manager.areNotificationsEnabled() || manager.getNotificationChannel(CHANNEL)?.importance == NotificationManager.IMPORTANCE_NONE) {
                endReason = "Interrompido: notificações desativadas"
                if (continuous) setRequested(this@BatteryWatchService, false)
                AppDiagnostics.event("battery-watch", "notifications-disabled")
                stopSelf(); return
            }
            try {
                val sample = BatteryReader.snapshot(this@BatteryWatchService)
                val percent = (sample["levelPercent"] as? Number)?.toInt()
                val temperature = (sample["temperatureC"] as? Number)?.toDouble()
                val current = (sample["currentMa"] as? Number)?.toDouble()
                val plugged = (sample["pluggedCode"] as? Number)?.toInt()?.let { it > 0 }
                val testId = activeTestId
                if (testId != null && testFirst) {
                    testFirst = false
                    val invalid = percent == null || when (testKind) {
                        "Solar", "Elétrico", "Power Bank" -> plugged != true
                        "Descarga" -> plugged != false
                        else -> false
                    }
                    if (invalid) { endReason = "Interrompido: leitura ou alimentação inicial inválida"; stopSelf(); return }
                }
                try { BatteryArchive.record(this@BatteryWatchService, sample, testId); logError = false }
                catch (_: Exception) { logError = true; if (testId != null) { endReason = "Interrompido: falha ao salvar leitura"; stopSelf(); return } }
                if (testId != null && SystemClock.elapsedRealtime() >= testDeadline) {
                    endReason = "Tempo concluído"; stopSelf(); return
                }
                val text = listOf(percent?.let { "$it%" }, temperature?.let { String.format(Locale.getDefault(), "%.1f °C", it) }, current?.let { String.format(Locale.getDefault(), "%+.0f mA", it) }).filterNotNull().joinToString(" · ")
                val target = sample["estimateTarget"] as? String
                val minutes = (sample["estimateMinutes"] as? Number)?.toInt()
                val estimate = if (target != null && minutes != null) BatteryTimeEstimate.Estimate(target, minutes).label()
                    else "Previsão indisponível"
                manager.notify(ID, notification((if (testId != null) "Teste $testKind · " else "") + text.ifBlank { "Leitura indisponível" } + if (logError) " · histórico indisponível" else "", percent, estimate))
                val preferences = getSharedPreferences("my_phone_alert_settings", MODE_PRIVATE)
                val alerts = policy.evaluate(percent, temperature, plugged,
                    preferences.getInt("low", 15).coerceIn(5,40), preferences.getInt("hot", 45).coerceIn(35,60))
                if (alerts.isNotEmpty()) manager.notify(ALERT_ID, Notification.Builder(this@BatteryWatchService, ALERTS)
                    .setSmallIcon(android.R.drawable.ic_dialog_alert).setContentTitle("Meu celular — alerta")
                    .setContentText(alerts.joinToString(" · ")).setStyle(Notification.BigTextStyle().bigText(alerts.joinToString("\n")))
                    .setContentIntent(openIntent()).setAutoCancel(true).build())
            } catch (_: Exception) { runCatching { manager.notify(ID, notification("Leitura indisponível")) } }
            if (activeTestId != null && SystemClock.elapsedRealtime() >= testDeadline) {
                endReason = "Tempo atingido; última leitura indisponível"; stopSelf(); return
            }
            handler.postDelayed(this, 15_000L)
        }
    }
    private fun openIntent() = PendingIntent.getActivity(this, ID, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    private fun notification(text: String, percent: Int? = null, estimate: String? = null): Notification {
        val stop = PendingIntent.getService(this, ID, Intent(this, BatteryWatchService::class.java).setAction(STOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val builder = Notification.Builder(this, CHANNEL)
        val icon = statusIcon.forPercent(percent)
        if (icon != null) builder.setSmallIcon(icon) else builder.setSmallIcon(R.drawable.ic_battery_status)
        return builder
            .setContentTitle(if (estimate == null) "Meu celular — bateria local" else "Meu celular · $estimate")
            .setContentText(text).setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(openIntent())
            .setOnlyAlertOnce(true).setOngoing(true).addAction(Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "Parar", stop).build()).build()
    }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val decision = BatteryWatchPolicy.decide(intent?.action == STOP, intent == null,
            intent?.hasExtra("testKind") == true, requested(this), active)
        if (decision == BatteryWatchPolicy.Start.STOP) {
            setRequested(this, false)
            endReason = "Finalizado manualmente"
            AppDiagnostics.event("battery-watch", "user-stop")
            stopSelf(); return START_NOT_STICKY
        }
        if (decision == BatteryWatchPolicy.Start.IGNORE) {
            if (active) return if (BatteryWatchPolicy.sticky(continuous, requested(this), visible(this))) START_STICKY else START_NOT_STICKY
            stopSelf(); return START_NOT_STICKY
        }
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Monitor de bateria local", NotificationManager.IMPORTANCE_LOW))
        manager.createNotificationChannel(NotificationChannel(ALERTS, "Alertas de bateria", NotificationManager.IMPORTANCE_DEFAULT))
        continuous = decision == BatteryWatchPolicy.Start.CONTINUOUS
        if (!visible(this)) {
            if (continuous) setRequested(this, false)
            AppDiagnostics.event("battery-watch", "notifications-disabled")
            stopSelf(); return START_NOT_STICKY
        }
        try {
            val initial = notification("Iniciando leitura…")
            if (Build.VERSION.SDK_INT >= 34) startForeground(ID, initial, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            else startForeground(ID, initial)
            if (!continuous) {
                val testIntent = requireNotNull(intent)
                val kind = requireNotNull(testIntent.getStringExtra("testKind"))
                val minutes = testIntent.getIntExtra("testMinutes", 0)
                activeTestId = BatteryArchive.begin(this, kind, minutes, testIntent.getStringExtra("testEquipment"))
                testKind = kind
                testDeadline = SystemClock.elapsedRealtime() + (if (minutes == 0) 1440 else minutes) * 60_000L
            }
            active = true
            AppDiagnostics.event("battery-watch", if (intent == null) "system-recreated" else if (continuous) "monitor-start" else "test-start")
            handler.post(tick)
            return if (continuous) START_STICKY else START_NOT_STICKY
        } catch (_: Exception) {
            endReason = "Interrompido: falha ao iniciar"
            if (continuous) setRequested(this, false)
            AppDiagnostics.event("battery-watch", "start-failed")
            stopSelf()
            return START_NOT_STICKY
        }
    }
    override fun onTaskRemoved(rootIntent: Intent?) {
        // Preserve the old finite-test behavior; continuous monitor owns its notification.
        if (activeTestId != null) {
            endReason = "Interrompido: tarefa removida"
            stopSelf()
        }
        AppDiagnostics.event("battery-watch", if (continuous) "task-removed-monitor-retained" else "task-removed-test-stop")
        super.onTaskRemoved(rootIntent)
    }
    override fun onDestroy() {
        activeTestId?.let { id -> try { BatteryArchive.end(this, id, endReason) } catch (_: Exception) {} }
        AppDiagnostics.event("battery-watch", if (continuous) "monitor-destroyed" else "test-destroyed")
        activeTestId = null
        active = false
        handler.removeCallbacksAndMessages(null)
        manager.cancel(ALERT_ID)
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}
