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
import alsistemas.uaisentinela.R
import java.util.Locale

/** User-started, visible, local-only monitor. No boot receiver or persistent authorization. */
class BatteryWatchService : Service() {
    companion object {
        const val STOP = "alsistemas.uaisentinela.BATTERY_WATCH_STOP"
        private const val CHANNEL = "my_phone_watch"
        private const val ALERTS = "my_phone_alerts"
        private const val ID = 39310
        private const val ALERT_ID = 39311
        @Volatile var activeTestId: String? = null
            private set
        @Volatile var active = false
            private set
    }
    private val handler = Handler(Looper.getMainLooper())
    private val policy = BatteryAlertPolicy()
    private val statusIcon = BatteryStatusIcon()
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
                        "Solar", "Elétrico" -> plugged != true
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
            } catch (_: Exception) { manager.notify(ID, notification("Leitura indisponível")) }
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
        if (intent == null || intent.action == STOP) { endReason = "Finalizado manualmente"; stopSelf(); return START_NOT_STICKY }
        if (active) return START_NOT_STICKY
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Monitor de bateria local", NotificationManager.IMPORTANCE_LOW))
        manager.createNotificationChannel(NotificationChannel(ALERTS, "Alertas de bateria", NotificationManager.IMPORTANCE_DEFAULT))
        if (!manager.areNotificationsEnabled() || manager.getNotificationChannel(CHANNEL).importance == NotificationManager.IMPORTANCE_NONE) {
            stopSelf(); return START_NOT_STICKY
        }
        try {
            val initial = notification("Iniciando leitura…")
            if (Build.VERSION.SDK_INT >= 34) startForeground(ID, initial, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            else startForeground(ID, initial)
            val kind = intent.getStringExtra("testKind")
            if (kind != null) {
                val minutes = intent.getIntExtra("testMinutes", 0)
                activeTestId = BatteryArchive.begin(this, kind, minutes)
                testKind = kind
                testDeadline = SystemClock.elapsedRealtime() + minutes * 60_000L
            }
            active = true
            handler.post(tick)
        } catch (_: Exception) { stopSelf() }
        return START_NOT_STICKY
    }
    override fun onDestroy() {
        activeTestId?.let { id -> try { BatteryArchive.end(this, id, endReason) } catch (_: Exception) {} }
        activeTestId = null
        active = false
        handler.removeCallbacksAndMessages(null)
        manager.cancel(ALERT_ID)
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}
