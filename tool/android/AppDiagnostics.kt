package alsistemas.uaisentinela

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.*
import alsistemas.uaisentinela.transmitter.PhoneCameraBackgroundService
import alsistemas.uaisentinela.transmitter.PhoneStreamDiagnostics
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/** Bounded local recorder; no image/audio capture, network upload or per-frame disk I/O. */
internal object AppDiagnostics {
    private val worker = Executors.newSingleThreadScheduledExecutor { Thread(it, "uaisentinela-diagnostics") }
    private val main = Handler(Looper.getMainLooper())
    private lateinit var app: Application
    private val events = ArrayDeque<JSONObject>()
    private val samples = ArrayDeque<JSONObject>()
    private var incidents = JSONArray()
    private var previous = JSONObject()
    private var lastExit = JSONObject()
    private var startedAt = 0L
    private var session = ""
    private var unhandled = false
    private var recoveryNeedsSaving = false
    private var recoveryBlocked = false
    private var recoveredFatalKeys = emptyList<String>()
    private var recoveredUiKeys = emptyList<String>()
    private var persistenceOk = true
    private var recoveryReady = false
    private var recoveryError: String? = null
    private var flutter = ""
    private var flutterAt = 0L
    private var lastPersistAt = 0L
    private val queuedEvents = AtomicInteger(0)
    private var lastCpu = 0L
    private var lastCpuAt = 0L
    private var lastBackgroundSampleAt = 0L
    @Volatile private var visible = 0
    @Volatile private var cachedSession = "{}"
    @Volatile private var mainAckAt = SystemClock.uptimeMillis()
    private val mainProbePending = AtomicBoolean(false)
    private val crashing = AtomicBoolean(false)
    @Volatile private var lastLauncherStage = "none"
    @Volatile private var launcherStageAt = 0L
    private val activityStates = java.util.IdentityHashMap<Activity, String>() // main thread only
    @Volatile private var activitySnapshot = "none"
    @Volatile private var homeSnapshot = "{}"

    fun homeState(roleHeld: Boolean?, isDefault: Boolean, known: Boolean, taskRoot: Boolean) {
        homeSnapshot = JSONObject().put("at", System.currentTimeMillis())
            .put("roleHeld", roleHeld ?: JSONObject.NULL).put("isDefault", isDefault)
            .put("resolvedKnown", known).put("taskRoot", taskRoot).toString()
    }

    fun launcherStage(stage: String) {
        lastLauncherStage = stage
        launcherStageAt = System.currentTimeMillis()
        event("launcher", stage)
    }

    fun launcherFailure(stage: String, error: Throwable) {
        // Do not store exception messages, Intent contents or identifiers of installed apps.
        val trace = error.javaClass.name + "\n" + error.stackTrace.take(20).joinToString("\n")
        event("launcher-error", stage + "\n" + trace, urgent = true)
    }

    private fun activityState(activity: Activity, state: String) {
        val name = activity.javaClass.simpleName
        if (name != "LauncherActivity" && name != "MainActivity") return
        if (state == "destroyed") activityStates.remove(activity) else activityStates[activity] = state
        activitySnapshot = activityStates.entries.map { "${it.key.javaClass.simpleName}=${it.value}" }
            .sorted().joinToString(", ").ifEmpty { "none" }
        event("launcher-lifecycle", "$name:$state instance=${System.identityHashCode(activity)} root=${activity.isTaskRoot} changingConfig=${activity.isChangingConfigurations} finishing=${activity.isFinishing}")
    }
    private val prefs get() = app.getSharedPreferences("automatic_diagnostics_v314", Context.MODE_PRIVATE)
    private val incidentPrefs get() = app.getSharedPreferences("automatic_incidents_v314", Context.MODE_PRIVATE)
    private val crashPrefs get() = app.getSharedPreferences("automatic_crash_v314", Context.MODE_PRIVATE)
    private val uiPrefs get() = app.getSharedPreferences("ui_diagnostic_breadcrumb_v319", Context.MODE_PRIVATE)

    /** Small synchronous checkpoint: survives a death before the event worker runs. */
    fun checkpointUiAction(detail: String) {
        if (!::app.isInitialized) return
        runCatching {
            val checkpoint = JSONObject().put("at", System.currentTimeMillis())
                .put("session", session).put("detail", DiagnosticPolicy.safe(detail, 256)).toString()
            uiPrefs.edit().putString("last", checkpoint)
                .putString(DiagnosticPolicy.uiKey(session), checkpoint).commit()
        }
    }


    fun initialize(application: Application) {
        app = application
        startedAt = System.currentTimeMillis()
        session = UUID.randomUUID().toString()
        // Seed identity before any Activity can fail; recovery must not replace it.
        cachedSession = JSONObject().put("session", session).put("startedAt", startedAt)
            .put("pid", android.os.Process.myPid()).put("updatedAt", startedAt)
            .put("version", runCatching { app.packageManager.getPackageInfo(app.packageName, 0).versionName }.getOrNull())
            .put("build", runCatching { app.packageManager.getPackageInfo(app.packageName, 0).longVersionCode }.getOrDefault(-1L))
            .toString()
        val delegate = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                if (crashing.compareAndSet(false, true)) {
                    // No worker locks, no telemetry/all-thread enumeration while crashing.
                    val trace = generateSequence(error) { it.cause }.take(4).joinToString("\nCaused by: ") {
                        it.javaClass.name + "\n" + it.stackTrace.take(35).joinToString("\n")
                    }
                    crashPrefs.edit().putString(DiagnosticPolicy.fatalKey(session), JSONObject()
                        .put("at", System.currentTimeMillis()).put("thread", DiagnosticPolicy.safe(thread.name, 100))
                        .put("trace", trace.take(12000)).put("launcherStage", lastLauncherStage)
                        .put("launcherStageAt", launcherStageAt).put("activities", activitySnapshot)
                        .put("pid", android.os.Process.myPid()).put("session", cachedSession).toString()).commit()
                }
            } catch (_: Throwable) { /* preserve the system crash handler even on OOM */ }
            finally {
                if (delegate != null) delegate.uncaughtException(thread, error)
                else { android.os.Process.killProcess(android.os.Process.myPid()); kotlin.system.exitProcess(10) }
            }
        }
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) { visible++; activityState(activity, "started"); event("ciclo", "Activity iniciada") }
            override fun onActivityStopped(activity: Activity) { visible = (visible - 1).coerceAtLeast(0); activityState(activity, "stopped"); event("ciclo", "Activity em segundo plano") }
            override fun onActivityCreated(activity: Activity, state: Bundle?) { activityState(activity, "created") }
            override fun onActivityResumed(activity: Activity) { activityState(activity, "resumed") }
            override fun onActivityPaused(activity: Activity) { activityState(activity, "paused") }
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) { activityState(activity, "destroyed") }
        })
        worker.execute {
            try { recoverAndStart() }
            catch (error: Exception) {
                recoveryBlocked = true; persistenceOk = false
                recoveryError = DiagnosticPolicy.safe(error.javaClass.simpleName, 100)
            }
            finally { recoveryReady = true }
        }
        worker.scheduleWithFixedDelay({ runCatching {
            val active = visible > 0 || PhoneCameraBackgroundService.running || MonitoringForegroundService.isRunning
            // Coleta reduzida de 30 s em cache, nao mantem servico ou wake lock.
            // Android pode suspender esta tarefa quando o processo estiver em cache.
            if (active) sample() else {
                val now = SystemClock.uptimeMillis()
                if (now - lastBackgroundSampleAt >= 30000L) {
                    lastBackgroundSampleAt = now
                    sample()
                }
            }
        } }, 10, 10, TimeUnit.SECONDS)
    }

    private fun json(value: String?) = runCatching { JSONObject(value ?: "{}") }.getOrDefault(JSONObject())
    private fun recoverAndStart() {
        previous = json(prefs.getString("current", null))
        incidents = runCatching { JSONArray(incidentPrefs.getString("incidents", "[]")) }.getOrDefault(JSONArray())
        // Capture only old keys; a new fatal write uses a different session key.
        val oldFatal = crashPrefs.all.filterKeys { DiagnosticPolicy.isPriorFatalKey(it, session) }
        recoveredFatalKeys = oldFatal.keys.toList()
        val fatal = oldFatal.values.map { json(it as? String) }
            .filter { it.has("at") && it.optLong("at") >= previous.optLong("startedAt") }
            .maxByOrNull { it.optLong("at") } ?: JSONObject()
        val fatalSession = json(fatal.optString("session"))
        if (fatalSession.has("session")) previous = fatalSession
        // A new UI action cannot replace the checkpoint of the previous session.
        val priorId = previous.optString("session")
        val oldUi = uiPrefs.all
        recoveredUiKeys = oldUi.keys.filter { DiagnosticPolicy.isPriorUiKey(it, session) }
        val lastUi = json((oldUi[DiagnosticPolicy.uiKey(priorId)] ?: oldUi["last"]) as? String)
        if (previous.optString("session").isNotEmpty() &&
            lastUi.optString("session") == previous.optString("session")) {
            previous.put("lastUiActionBeforeExit", lastUi)
        }
        val oldStart = previous.optLong("startedAt")
        val oldUpdated = previous.optLong("updatedAt")
        val oldPid = previous.optInt("pid", -1)
        if (Build.VERSION.SDK_INT >= 30 && oldStart > 0) {
            runCatching {
                val manager = app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                val now = System.currentTimeMillis()
                val exit = manager.getHistoricalProcessExitReasons(app.packageName, 0, 20)
                    .filter { it.processName == app.packageName && DiagnosticPolicy.belongsToSession(
                        oldStart, oldUpdated, oldPid, it.timestamp, it.pid, now
                    ) }
                    .maxByOrNull { it.timestamp }
                if (exit != null) lastExit = JSONObject().put("at", exit.timestamp).put("reason", exit.reason)
                    .put("pid", exit.pid).put("status", exit.status).put("importance", exit.importance)
                    .put("pssKiB", exit.pss).put("rssKiB", exit.rss)
                    .put("processState", when (exit.importance) {
                        100 -> "foreground"; 125 -> "foreground_service"; 200 -> "visible"
                        300 -> "service"; 400 -> "cached"; else -> "other"
                    })
                    .put("details", DiagnosticPolicy.safe(exit.description.orEmpty(), 500))
                    .put("classification", DiagnosticPolicy.assessExit(exit.reason, exit.status, exit.importance)?.reason
                        ?: "Sem evidência de falha")
                // ANR trace is text; native tombstones may be binary protobuf.
                if (exit?.reason == 6) runCatching {
                    exit.traceInputStream?.use { stream ->
                        val bytes = ByteArray(32768)
                        var length = 0
                        while (length < bytes.size) {
                            val count = stream.read(bytes, length, bytes.size - length)
                            if (count <= 0) break
                            length += count
                        }
                        lastExit.put("anrMethodsPartial", DiagnosticPolicy.anrMethods(String(bytes, 0, length, Charsets.UTF_8)))
                    }
                }
            }.onFailure { recoveryError = "historical_exit_unavailable" }
        }
        val assessed = if (lastExit.has("reason")) DiagnosticPolicy.assessExit(
            lastExit.optInt("reason"), lastExit.optInt("status"), lastExit.optInt("importance")
        ) else null
        val reason = when {
            fatal.has("at") -> "Falha Java/Kotlin não tratada"
            assessed != null -> assessed.reason
            previous.optBoolean("unhandled") && !lastExit.has("reason") ->
                "Erro Flutter/Dart registrado antes do encerramento (causa da saída não confirmada)"
            else -> null
        }
        val severity = when {
            fatal.has("at") -> "error"
            assessed != null -> assessed.severity
            else -> "warning"
        }
        if (reason != null) {
            val id = previous.optString("session").ifEmpty { "fatal-${fatal.optLong("at")}" }
            val alreadySaved = (0 until incidents.length()).any { incidents.optJSONObject(it)?.optString("id") == id }
            if (!alreadySaved && incidentPrefs.getString("acknowledged", "") != id) {
                val item = JSONObject().put("id", id).put("reason", reason)
                    .put("severity", severity).put("sourceVersion", previous.optString("version", "desconhecida"))
                    .put("sourceBuild", previous.optInt("build", -1))
                    .put("detectedAt", System.currentTimeMillis()).put("lastExit", lastExit)
                    .put("session", previous).put("fatal", fatal)
                if (incidents.length() >= 3) incidents.remove(0)
                incidents.put(item)
            }
        }
        // Save frozen evidence BEFORE replacing the prior session or clearing fatal.
        val persisted = incidentPrefs.edit().putString("incidents", incidents.toString()).commit()
        recoveryNeedsSaving = !persisted
        persistenceOk = persisted
        if (persisted) clearRecoveredEvidence()
        PhoneStreamDiagnostics.initialize(app)
        runCatching { sample() }.onFailure { persistenceOk = false }
    }

    private fun clearRecoveredEvidence() {
        // Remove exactly the keys captured during recovery, never the current session.
        if (recoveredFatalKeys.isNotEmpty()) {
            val edit = crashPrefs.edit()
            recoveredFatalKeys.forEach { edit.remove(it) }
            if (edit.commit()) recoveredFatalKeys = emptyList()
        }
    }

    private fun clearRecoveredUi() {
        if (recoveredUiKeys.isNotEmpty()) {
            val edit = uiPrefs.edit()
            recoveredUiKeys.forEach { edit.remove(it) }
            if (edit.commit()) recoveredUiKeys = emptyList()
        }
    }

    fun event(source: String, detail: String, isUnhandled: Boolean = false, urgent: Boolean = false) {
        val observedAt = System.currentTimeMillis()
        if (queuedEvents.incrementAndGet() > 64) { queuedEvents.decrementAndGet(); return }
        worker.execute { try { runCatching {
            if (isUnhandled) unhandled = true
            events.addLast(JSONObject().put("at", observedAt)
                .put("source", DiagnosticPolicy.safe(source, 100)).put("detail", DiagnosticPolicy.safe(detail, 2400)))
            while (events.size > 120) events.removeFirst()
            if (isUnhandled || urgent || SystemClock.uptimeMillis() - lastPersistAt >= 2000) persist()
        } } finally { queuedEvents.decrementAndGet() } }
    }

    /** Process background-memory signals without blocking the Android callback. */
    fun trimMemory(level: Int) {
        event("Android", "onTrimMemory=$level")
        if (level >= 60) worker.execute { runCatching {
            val now = SystemClock.uptimeMillis()
            // First high-pressure signal triggers an early sample; bursts are throttled.
            if (now - lastBackgroundSampleAt >= 10000L) {
                lastBackgroundSampleAt = now
                sample()
            }
        } }
    }

    fun heartbeat(value: String) {
        worker.execute { flutter = DiagnosticPolicy.safe(value, 2000); flutterAt = SystemClock.uptimeMillis() }
    }

    fun report(callback: (String) -> Unit) {
        worker.execute {
            val result = runCatching { JSONObject().put("automatic", true).put("sampleIntervalSeconds", 10).put("backgroundSampleIntervalSeconds", 30)
                .put("recoveryReady", recoveryReady).put("recoveryError", recoveryError)
                .put("recoveryBlocked", recoveryBlocked).put("home", json(homeSnapshot))
                .put("retainedSamples", 60).put("retainedEvents", 120).put("uiActionsImmediate", true).put("persistenceOk", persistenceOk)
                .put("pendingIncidents", incidents)
                .put("lastExit", lastExit).put("lastUiAction", json(uiPrefs.getString("last", null)))
                .put("previousSession", previous)
                .put("launcherStage", lastLauncherStage).put("launcherStageAt", launcherStageAt)
                .put("activities", activitySnapshot).put("currentSession", json(cachedSession)).toString() }.getOrDefault("{}")
            main.post { callback(result) }
        }
    }

    fun acknowledge(id: String, callback: (Boolean) -> Unit) {
        worker.execute {
            if (recoveryBlocked || recoveryNeedsSaving) { main.post { callback(false) }; return@execute }
            val retained = JSONArray()
            for (i in 0 until incidents.length()) if (incidents.getJSONObject(i).optString("id") != id) retained.put(incidents.getJSONObject(i))
            val ok = runCatching { incidentPrefs.edit().putString("incidents", retained.toString()).putString("acknowledged", id).commit() }.getOrDefault(false)
            if (ok) incidents = retained
            main.post { callback(ok) }
        }
    }

    private fun sample() {
        val now = SystemClock.uptimeMillis()
        val uiAge = (now - mainAckAt).coerceAtLeast(0)
        if (mainProbePending.compareAndSet(false, true)) main.post {
            mainAckAt = SystemClock.uptimeMillis(); mainProbePending.set(false)
        }
        val runtime = Runtime.getRuntime()
        val memory = ActivityManager.MemoryInfo()
        (app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(memory)
        val cpu = android.os.Process.getElapsedCpuTime()
        val cpuPercent = if (lastCpuAt > 0 && now > lastCpuAt) (cpu - lastCpu) * 100.0 / (now - lastCpuAt) else -1.0
        lastCpu = cpu; lastCpuAt = now
        val power = app.getSystemService(Context.POWER_SERVICE) as PowerManager
        val battery = app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val connectivity = app.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = connectivity.getNetworkCapabilities(connectivity.activeNetwork)
        val sample = JSONObject().put("at", System.currentTimeMillis()).put("uptimeMs", now)
            .put("foreground", visible > 0).put("interactive", power.isInteractive)
            .put("powerSave", power.isPowerSaveMode).put("thermalStatus", power.currentThermalStatus)
            .put("javaHeapBytes", runtime.totalMemory() - runtime.freeMemory()).put("javaHeapMaxBytes", runtime.maxMemory())
            .put("nativeHeapBytes", Debug.getNativeHeapAllocatedSize())
            .put("processPssKiB", Debug.getPss()).put("availableRamBytes", memory.availMem)
            .put("lowMemory", memory.lowMemory).put("totalRamBytes", memory.totalMem)
            .put("freeStorageBytes", app.filesDir.usableSpace)
            .put("uidRxBytes", TrafficStats.getUidRxBytes(app.applicationInfo.uid))
            .put("uidTxBytes", TrafficStats.getUidTxBytes(app.applicationInfo.uid))
            .put("processCpuPercentOneCore", cpuPercent).put("mainHeartbeatAgeMs", uiAge)
            .put("flutterHeartbeatAgeMs", if (flutterAt > 0) now - flutterAt else -1)
            .put("flutter", flutter).put("cameraPermission", app.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
            .put("wifi", net?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true)
            .put("cellular", net?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true)
            .put("internetValidated", net?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true)
            .put("batteryLevel", battery?.getIntExtra("level", -1) ?: -1)
            .put("batteryScale", battery?.getIntExtra("scale", -1) ?: -1)
            .put("batteryTemperatureTenthsC", battery?.getIntExtra("temperature", -1) ?: -1)
            .put("plugged", battery?.getIntExtra("plugged", -1) ?: -1)
            .put("transmitter", PhoneCameraBackgroundService.automaticMetrics())
        // Only inspect the main stack after a missed probe while foreground; never label it ANR.
        if (visible > 0 && uiAge > 20000) sample.put("mainStallStack", Looper.getMainLooper().thread.stackTrace.take(20).joinToString("\n"))
        samples.addLast(sample)
        while (samples.size > 60) samples.removeFirst()
        persist()
    }

    private fun persist() {
        if (session.isEmpty() || recoveryBlocked) return
        if (recoveryNeedsSaving) {
            persistenceOk = incidentPrefs.edit().putString("incidents", incidents.toString()).commit()
            if (!persistenceOk) return // Never overwrite the only previous-session evidence.
            recoveryNeedsSaving = false
            clearRecoveredEvidence()
        }
        lastPersistAt = SystemClock.uptimeMillis()
        val info = app.packageManager.getPackageInfo(app.packageName, 0)
        cachedSession = JSONObject().put("session", session).put("startedAt", startedAt)
            .put("pid", android.os.Process.myPid())
            .put("updatedAt", System.currentTimeMillis()).put("version", info.versionName)
            .put("build", info.longVersionCode).put("model", Build.MODEL).put("manufacturer", Build.MANUFACTURER)
            .put("android", Build.VERSION.RELEASE).put("sdk", Build.VERSION.SDK_INT)
            .put("abis", JSONArray(Build.SUPPORTED_ABIS.toList())).put("unhandled", unhandled)
            .put("launcherStage", lastLauncherStage).put("launcherStageAt", launcherStageAt).put("activities", activitySnapshot)
            .put("home", json(homeSnapshot)).put("events", JSONArray(events.toList())).put("samples", JSONArray(samples.toList()))
            .put("transmission", DiagnosticPolicy.safe(PhoneCameraBackgroundService.automaticReport(), 24000))
            .put("rtspStage", app.getSharedPreferences("rtsp_diagnostics", Context.MODE_PRIVATE).getString("stage", "none"))
            .toString()
        persistenceOk = prefs.edit().putString("current", cachedSession).commit() // worker only, bounded to 60 samples/120 events
        if (persistenceOk) clearRecoveredUi()
    }
}
