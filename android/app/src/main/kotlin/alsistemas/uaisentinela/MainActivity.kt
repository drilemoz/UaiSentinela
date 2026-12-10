package alsistemas.uaisentinela

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaRecorder
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.Debug
import android.os.Environment
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibratorManager
import android.os.Vibrator
import android.os.VibrationEffect
import android.provider.Settings
import android.provider.OpenableColumns
import android.provider.MediaStore
import android.net.Uri
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.view.WindowManager
import android.webkit.MimeTypeMap
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodCall
import alsistemas.uaisentinela.launcher.LauncherModuleRequest
import alsistemas.uaisentinela.launcher.LauncherSyncCenter
import alsistemas.uaisentinela.meucelular.BatteryReader
import alsistemas.uaisentinela.meucelular.SharedDeviceResources
import alsistemas.uaisentinela.meucelular.BatteryWatchService
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.EventChannel
import java.io.File
import java.nio.ByteBuffer
import java.security.KeyStore
import java.security.SecureRandom
import java.io.ByteArrayOutputStream
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.math.max
import kotlin.math.min

class MainActivity : FlutterActivity() {
    private fun nativeTransmitterStatus(): Map<String, Any?> {
        val service = alsistemas.uaisentinela.transmitter.PhoneCameraBackgroundService
        return mapOf(
            "running" to service.running,
            "starting" to service.starting,
            "releasing" to service.releasing,
            "recording" to service.recording,
            "scenePhotosEnabled" to getSharedPreferences("phone_video", MODE_PRIVATE)
                .getBoolean(service.SCENE_PHOTOS_PREF, false),
            "scenePhotosSaved" to service.scenePhotosSaved,
            "recorderAccepted" to service.recorderAccepted,
            "recorderBusyDropped" to service.recorderBusyDropped,
            "ready" to (service.running && service.firstFramePublished),
            "url" to service.streamUrl,
            "phase" to service.startupPhase,
            "error" to service.lastError,
            "seconds" to (if (service.running && service.transmissionStartedMs > 0L)
                (SystemClock.elapsedRealtime() - service.transmissionStartedMs).coerceAtLeast(0) / 1000 else 0L)
        )
    }

    private val backgroundChannelName = "uaisentinela/background"
    private val nativeChannelName = "uaisentinela/native"
    private val lanScanSupport by lazy { LanScanSupport(this) }
    private var media3RtspViews: Media3RtspPlatformViewFactory? = null
    private val compassChannelName = "uaisentinela/compass"
    private var launcherModulesChannel: MethodChannel? = null
    private var alSystemsCenter: LauncherSyncCenter? = null
    private var alSystemsUiResumed = false
    private var pendingNotificationPermission: MethodChannel.Result? = null
    private var pendingCameraPermission: MethodChannel.Result? = null
    private var pendingLocalNetworkPermission: MethodChannel.Result? = null
    private var cameraPermissionRequestInFlight: Boolean = false
    private var localNetworkPermissionRequestInFlight: Boolean = false
    private var resumeMonitorRequested: Boolean = false
    private val alertAudio by lazy { AlertAudioPlayer(this, AudioResourceCatalog.all) }
    private var monitorFullscreen = false
    private var pendingAudioImportResult: MethodChannel.Result? = null
    private var pendingAudioImportSlot: String? = null
    private var pendingDocumentSaveResult: MethodChannel.Result? = null
    private var pendingOfflineMapImportResult: MethodChannel.Result? = null
    private var pendingSettingsBackupResult: MethodChannel.Result? = null
    private var pendingApiArchiveResult: MethodChannel.Result? = null
    private var pendingDocumentBytes: ByteArray? = null
    private var pendingDocumentMimeType: String? = null
    private var pendingRecordingPermissionResult: MethodChannel.Result? = null
    private var pendingRecordingPermissionSlot: String? = null
    private var audioRecorder: MediaRecorder? = null
    private var audioRecordingTempFile: File? = null
    private var audioRecordingSlot: String? = null
    private var bikeBrightnessOverride: Float? = null
    private var lastCpuWallMs: Long? = null
    private var lastCpuProcessMs: Long? = null
    private var compassStreamHandler: CompassStreamHandler? = null

    private val notificationPermissionRequestCode = 4412
    private val cameraPermissionRequestCode = 4413
    private val localNetworkPermissionRequestCode = 4414
    private val audioImportRequestCode = 4415
    private val recordAudioPermissionRequestCode = 4416
    private val documentSaveRequestCode = 4417
    private val offlineMapImportRequestCode = 4418
    private val apiArchiveImportRequestCode = 4419
    private val settingsBackupRequestCode = 4420

    private companion object {
        // A chave do Maps SDK é obtida exclusivamente do manifesto do APK.
        // A chave criptografada do usuario fica disponível para gerenciamento,
        // mas não modifica o manifesto nem ativa o SDK nesta instalacao.
        var googleMapsBuildKey: String? = null
        var googleMapsBuildKeyLoaded: Boolean = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        resumeMonitorRequested = intent?.getBooleanExtra("resume_monitor", false) == true
        super.onCreate(savedInstanceState)
    }

    override fun onPostResume() {
        super.onPostResume()
        alSystemsUiResumed = true
        launcherModulesChannel?.invokeMethod("available", null)
        media3RtspViews?.resumeAll()
        volumeControlStream = AudioManager.STREAM_MUSIC
        window.decorView.post { MonitorSystemUi.apply(window, monitorFullscreen) }
    }

    override fun onPause() {
        alSystemsUiResumed = false
        alSystemsCenter?.close()
        media3RtspViews?.pauseAll()
        super.onPause()
    }

    override fun onDestroy() {
        alSystemsCenter?.close()
        alSystemsCenter = null
        pendingSettingsBackupResult?.success(null)
        pendingSettingsBackupResult = null
        launcherModulesChannel?.setMethodCallHandler(null)
        launcherModulesChannel = null
        media3RtspViews?.disposeAll()
        media3RtspViews = null
        lanScanSupport.multicast(false)
        compassStreamHandler?.dispose()
        compassStreamHandler = null
        alertAudio.close()
        try { audioRecorder?.stop() } catch (_: Throwable) {}
        try { audioRecorder?.release() } catch (_: Throwable) {}
        audioRecorder = null
        audioRecordingTempFile?.delete()
        audioRecordingTempFile = null
        audioRecordingSlot = null
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        LauncherModuleRequest.peek(SystemClock.elapsedRealtime())?.let {
            AppDiagnostics.event("launcher-module", "mainNewIntent id=${it["token"]} instance=${System.identityHashCode(this)}")
        }
        if (intent.getBooleanExtra("resume_monitor", false)) resumeMonitorRequested = true
        launcherModulesChannel?.invokeMethod("available", null)
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        media3RtspViews = Media3RtspPlatformViewFactory(flutterEngine.dartExecutor.binaryMessenger)
        flutterEngine.platformViewsController.registry.registerViewFactory(
            "uaisentinela/media3_rtsp", media3RtspViews!!
        )
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "uaisentinela/transmitter_exclusive")
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "setExclusive" -> {
                        val enabled = call.argument<Boolean>("enabled") == true
                        TransmitterExclusiveMode.apply(this, enabled)
                        result.success(null)
                    }
                    "isExclusive" -> result.success(TransmitterExclusiveMode.enabled(this))
                    else -> result.notImplemented()
                }
            }
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, backgroundChannelName)
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "acquire", "start" -> {
                        if (TransmitterExclusiveMode.enabled(this)) {
                            result.success(false)
                            return@setMethodCallHandler
                        }
                        val usesCamera = call.argument<Boolean>("usesCamera") ?: true
                        if (usesCamera && checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                            result.success(false)
                            return@setMethodCallHandler
                        }
                        val owner = call.argument<String>("owner")?.takeIf { it.isNotBlank() } ?: "legacy"
                        val statusText = call.argument<String>("statusText")
                            ?: if (usesCamera) "Preparando câmera e IA…" else "Preparando monitoramento…"
                        val serviceIntent = Intent(this, MonitoringForegroundService::class.java).apply {
                            action = MonitoringForegroundService.actionAcquire
                            putExtra(MonitoringForegroundService.extraOwner, owner)
                            putExtra(MonitoringForegroundService.extraUsesCamera, usesCamera)
                            putExtra(MonitoringForegroundService.extraStatusText, statusText)
                        }
                        try {
                            startForegroundService(serviceIntent)
                            result.success(true)
                        } catch (error: Throwable) {
                            result.error("foreground_service", error.message, null)
                        }
                    }
                    "release" -> {
                        val owner = call.argument<String>("owner")?.takeIf { it.isNotBlank() } ?: "legacy"
                        if (MonitoringForegroundService.isRunning) {
                            startService(Intent(this, MonitoringForegroundService::class.java).apply {
                                action = MonitoringForegroundService.actionRelease
                                putExtra(MonitoringForegroundService.extraOwner, owner)
                            })
                        }
                        result.success(true)
                    }
                    "stop" -> {
                        if (MonitoringForegroundService.isRunning) {
                            startService(Intent(this, MonitoringForegroundService::class.java).apply {
                                action = MonitoringForegroundService.actionRelease
                                putExtra(MonitoringForegroundService.extraOwner, "legacy")
                            })
                        }
                        result.success(null)
                    }
                    "heartbeat" -> {
                        MonitoringForegroundService.recordFlutterHeartbeat(this)
                        result.success(true)
                    }
                    "updateStatus" -> {
                        val text = call.argument<String>("text") ?: MonitoringForegroundService.defaultStatusText
                        MonitoringForegroundService.updateNotification(this, text)
                        result.success(true)
                    }
                    "status" -> {
                        val powerManager = getSystemService(PowerManager::class.java)
                        result.success(mapOf(
                            "running" to MonitoringForegroundService.isRunning,
                            "usesCamera" to MonitoringForegroundService.usesCamera,
                            "statusText" to MonitoringForegroundService.lastStatusText,
                            "startedAtElapsedRealtime" to MonitoringForegroundService.startedAtElapsedRealtime,
                            "screenInteractive" to powerManager.isInteractive,
                            "flutterHeartbeatFresh" to MonitoringForegroundService.flutterHeartbeatFresh(),
                            "lastFlutterHeartbeatElapsedRealtime" to MonitoringForegroundService.lastFlutterHeartbeatElapsedRealtime,
                            "leaseCount" to MonitoringForegroundService.leaseCount,
                        ))
                    }
                    "isRunning" -> result.success(MonitoringForegroundService.isRunning)
                    "consumeResumeRequest" -> {
                        val requested = resumeMonitorRequested || intent?.getBooleanExtra("resume_monitor", false) == true
                        resumeMonitorRequested = false
                        intent?.removeExtra("resume_monitor")
                        result.success(requested)
                    }
                    "configureRecovery" -> {
                        val enabled = call.argument<Boolean>("enabled") ?: false
                        val schedule = call.argument<String>("schedule") ?: ""
                        getSharedPreferences("monitor_recovery", Context.MODE_PRIVATE)
                            .edit()
                            .putBoolean("enabled", enabled)
                            .putString("schedule", schedule)
                            .apply()
                        result.success(true)
                    }
                    else -> result.notImplemented()
                }
            }

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "uaisentinela/launcher")
            .setMethodCallHandler { call, result ->
                if (call.method == "alSystemsLocalStatus") {
                    val center = alSystemsCenter ?: LauncherSyncCenter(this).also { alSystemsCenter = it }
                    // Keystore and local receipts are read off the UI thread. No remote request.
                    Thread {
                        val status = center.localStatus()
                        runOnUiThread { result.success(status) }
                    }.start()
                } else if (call.method == "openAlSystems") {
                    try {
                        check(alSystemsUiResumed && !isFinishing && !isDestroyed)
                        val center = alSystemsCenter ?: LauncherSyncCenter(this).also { alSystemsCenter = it }
                        center.show()
                        result.success(true)
                    } catch (_: Exception) {
                        result.error("al_systems_unavailable", "Painel indisponível", null)
                    }
                } else if (call.method != "openPreview" && call.method != "openLauncherSettings") {
                    result.notImplemented()
                } else {
                    try {
                        val target = Intent(this, alsistemas.uaisentinela.launcher.LauncherActivity::class.java)
                        if (call.method == "openLauncherSettings") target.putExtra("open_launcher_settings", true)
                        startActivity(target)
                        result.success(true)
                    } catch (error: Exception) {
                        result.error("launcher_unavailable", error.message, null)
                    }
                }
            }

        launcherModulesChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, LauncherModuleRequest.CHANNEL)
        launcherModulesChannel?.setMethodCallHandler { call, result ->
            when (call.method) {
                "peek" -> {
                    val request = LauncherModuleRequest.peek(SystemClock.elapsedRealtime())
                    request?.let { AppDiagnostics.event("launcher-module", "received id=${it["token"]} origin=${it["origin"]} target=${it["id"]}") }
                    result.success(request)
                }
                "isCurrent" -> result.success(LauncherModuleRequest.peek(SystemClock.elapsedRealtime())?.get("token") == call.argument<String>("token") && call.argument<String>("token") != null)
                "acknowledge" -> {
                    val token = call.argument<String>("token")
                    val outcome = call.argument<String>("outcome")
                    val request = LauncherModuleRequest.peek(SystemClock.elapsedRealtime())
                    val accepted = token != null && LauncherModuleRequest.validOutcome(outcome) &&
                        LauncherModuleRequest.acknowledge(token, SystemClock.elapsedRealtime())
                    if (accepted && request != null) AppDiagnostics.event("launcher-module",
                        "handled id=$token origin=${request["origin"]} target=${request["id"]} outcome=$outcome")
                    result.success(accepted)
                }
                else -> result.notImplemented()
            }
        }

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "uaisentinela/settings_backup")
            .setMethodCallHandler { call, result ->
                try {
                    val store = alsistemas.uaisentinela.launcher.LauncherBackupStore(this)
                    when (call.method) {
                        "snapshotHome" -> result.success(store.export())
                        "validateHome" -> { store.decode(call.argument<String>("json") ?: error("Backup ausente")); result.success(true) }
                        "restoreHome" -> { store.restore(call.argument<String>("json") ?: error("Backup ausente")); result.success(true) }
                        "pickBackup" -> {
                            if (pendingSettingsBackupResult != null) result.success(null)
                            else {
                                pendingSettingsBackupResult = result
                                try {
                                    startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                                        addCategory(Intent.CATEGORY_OPENABLE)
                                        type = "*/*"
                                    }, settingsBackupRequestCode)
                                } catch (error: Exception) { pendingSettingsBackupResult = null; throw error }
                            }
                        }
                        else -> result.notImplemented()
                    }
                } catch (_: Exception) { result.error("settings_backup", "Falha na operação de backup; confira o arquivo e as preferências.", null) }
            }

        // Instalador seguro das atualizações publicadas no GitHub Releases.
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "uaisentinela/updates")
            .setMethodCallHandler { call, result ->
                UaiSentinelaUpdateInstaller.handle(this, call, result)
            }

        // Núcleo nativo Minha Câmera (MCRP v1), independente do ciclo de vida Flutter.
        // O serviço só inicia mediante ação do usuário com a Activity em primeiro plano.
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "uaisentinela/native_transmitter")
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "status" -> result.success(nativeTransmitterStatus())
                    "start" -> {
                        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                            result.error("camera_permission", "Permita a câmera antes de transmitir.", null)
                        } else {
                            try {
                                alsistemas.uaisentinela.transmitter.PhoneCameraBackgroundService.command(
                                    this, alsistemas.uaisentinela.transmitter.PhoneCameraBackgroundService.ACTION_START
                                )
                                result.success(true)
                            } catch (error: Exception) {
                                result.error("native_transmitter_start", error.message, null)
                            }
                        }
                    }
                    "stop" -> {
                        try {
                            val service = alsistemas.uaisentinela.transmitter.PhoneCameraBackgroundService
                            // streamUrl continua presente em pausa remota, mesmo com running=false.
                            if (service.running || service.starting || service.releasing || service.streamUrl != null) {
                                service.command(this, service.ACTION_STOP)
                            }
                            result.success(true)
                        } catch (error: Exception) {
                            result.error("native_transmitter_stop", error.message, null)
                        }
                    }
                    "scenePhotos" -> {
                        val enabled = call.argument<Boolean>("enabled")
                        if (enabled == null) result.error("invalid_setting", "Estado obrigatório", null)
                        else {
                            val transmitter = alsistemas.uaisentinela.transmitter.PhoneCameraBackgroundService
                            // A Activity visível salva a preferência mesmo sem transmissão.
                            getSharedPreferences("phone_video", MODE_PRIVATE).edit()
                                .putBoolean(transmitter.SCENE_PHOTOS_PREF, enabled).apply()
                            if (transmitter.running) transmitter.commandScenePhotos(this, enabled)
                            result.success(true)
                        }
                    }
                    "record" -> {
                        val service = alsistemas.uaisentinela.transmitter.PhoneCameraBackgroundService
                        if (!service.running || service.starting) {
                            result.error("not_running", "Aguarde o início da transmissão.", null)
                        } else {
                            try {
                                service.command(this, service.ACTION_RECORD)
                                result.success(true)
                            } catch (error: Exception) {
                                result.error("native_transmitter_record", error.message, null)
                            }
                        }
                    }
                    else -> result.notImplemented()
                }
            }

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "uaisentinela/radio")
            .setMethodCallHandler { call, result ->
                // Bloqueia na ponte, antes mesmo de criar o servico e seu callback de rede.
                if (TransmitterExclusiveMode.enabled(this) &&
                    call.method != "status" && call.method != "stop") {
                    result.success(false)
                    return@setMethodCallHandler
                }
                when (call.method) {
                    "play" -> {
                        val url = call.argument<String>("url").orEmpty()
                        val parsed = Uri.parse(url)
                        if (parsed.scheme !in listOf("https", "http") || parsed.host.isNullOrBlank()) {
                            result.error("invalid_url", "Informe uma URL HTTP(S) de áudio válida.", null)
                        } else {
                            try {
                                val serviceIntent = Intent(this, RadioPlaybackService::class.java)
                                    .setAction(RadioPlaybackService.actionPlay)
                                    .putExtra(RadioPlaybackService.extraUrl, url)
                                    .putExtra(RadioPlaybackService.extraName, call.argument<String>("name").orEmpty())
                                    .putExtra(RadioPlaybackService.extraVolume,
                                        (call.argument<Double>("volume") ?: 0.8).toFloat())
                                    .putExtra(RadioPlaybackService.extraBitrate,
                                        call.argument<Int>("bitrate") ?: 0)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
                                else startService(serviceIntent)
                                result.success(true)
                            } catch (error: Exception) {
                                result.error("radio_start", error.message, null)
                            }
                        }
                    }
                    "stop" -> {
                        stopService(Intent(this, RadioPlaybackService::class.java))
                        result.success(true)
                    }
                    "pause", "resume" -> {
                        val action = if (call.method == "pause")
                            RadioPlaybackService.actionPause else RadioPlaybackService.actionResume
                        startService(Intent(this, RadioPlaybackService::class.java).setAction(action))
                        result.success(true)
                    }
                    "setVolume" -> {
                        val volume = (call.argument<Double>("volume") ?: 0.8)
                            .toFloat().coerceIn(0f, 1f)
                        startService(Intent(this, RadioPlaybackService::class.java)
                            .setAction(RadioPlaybackService.actionSetVolume)
                            .putExtra(RadioPlaybackService.extraVolume, volume))
                        result.success(true)
                    }
                    "status" -> result.success(mapOf(
                        "state" to RadioPlaybackService.state,
                        "station" to RadioPlaybackService.station,
                        "url" to RadioPlaybackService.streamUrl,
                        "volume" to RadioPlaybackService.volume.toDouble(),
                        "bitrate" to RadioPlaybackService.bitrateKbps,
                        "estimatedBytes" to RadioPlaybackService.estimatedBytes,
                        "nowPlaying" to RadioPlaybackService.nowPlaying,
                    ))
                    else -> result.notImplemented()
                }
            }

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, nativeChannelName)
            .setMethodCallHandler { call, result -> handleNativeCall(call, result) }

        compassStreamHandler?.dispose()
        compassStreamHandler = CompassStreamHandler(this).also { handler ->
            EventChannel(flutterEngine.dartExecutor.binaryMessenger, compassChannelName)
                .setStreamHandler(handler)
        }
    }

    private fun handleNativeCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "automaticDiagnostics" -> AppDiagnostics.report { result.success(it) }
            "diagnosticHeartbeat" -> {
                AppDiagnostics.heartbeat(call.argument<String>("value").orEmpty())
                result.success(null)
            }
            "diagnosticEvent" -> {
                if (call.argument<String>("source") == "UI" &&
                    call.argument<Boolean>("urgent") == true) {
                    AppDiagnostics.checkpointUiAction(call.argument<String>("detail").orEmpty())
                }
                AppDiagnostics.event(call.argument<String>("source").orEmpty(),
                    call.argument<String>("detail").orEmpty(), call.argument<Boolean>("unhandled") == true,
                    call.argument<Boolean>("urgent") == true)
                result.success(null)
            }
            "acknowledgeDiagnostic" -> AppDiagnostics.acknowledge(call.argument<String>("id").orEmpty()) { result.success(it) }
            "lanScanRange" -> {
                try { result.success(lanScanSupport.range()) }
                catch (error: Exception) { result.error("lan_range", error.message, null) }
            }
            "lanMulticastLock" -> {
                result.success(lanScanSupport.multicast(call.argument<Boolean>("enabled") == true))
            }
            "markRtspStage" -> {
                try {
                    val stage = call.argument<String>("stage").orEmpty()
                    val host = call.argument<String>("host").orEmpty().take(255)
                    val allowed = setOf(
                        "open_requested", "source_start", "controller_created",
                        "preview_requested", "buffering", "playing", "player_error",
                        "source_error", "stopped"
                    )
                    if (stage !in allowed) {
                        result.error("rtsp_stage", "Etapa RTSP desconhecida", null)
                    } else {
                        val preferences = getSharedPreferences("rtsp_diagnostics", Context.MODE_PRIVATE)
                        val now = System.currentTimeMillis()
                        val editor = preferences.edit()
                            .putString("stage", stage)
                            .putLong("updatedAtMs", now)
                            .putBoolean("active", stage !in setOf("stopped", "player_error", "source_error"))
                        if (stage == "open_requested") {
                            editor.putLong("attemptAtMs", now).putString("host", host)
                        }
                        // commit sincrono: o proximo processo consegue ler a ultima etapa
                        // mesmo se o LibVLC encerrar o processo antes do log Dart.
                        result.success(editor.commit())
                    }
                } catch (error: Throwable) {
                    result.error("rtsp_stage", error.message, null)
                }
            }
            "getRtspDiagnostics" -> {
                try {
                    val preferences = getSharedPreferences("rtsp_diagnostics", Context.MODE_PRIVATE)
                    val attempt = preferences.getLong("attemptAtMs", 0L)
                    val state = mutableMapOf<String, Any?>(
                        "stage" to preferences.getString("stage", "none"),
                        "host" to preferences.getString("host", ""),
                        "attemptAtMs" to attempt,
                        "updatedAtMs" to preferences.getLong("updatedAtMs", 0L),
                        "active" to preferences.getBoolean("active", false),
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && attempt > 0L) {
                        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                        val exit = manager.getHistoricalProcessExitReasons(packageName, 0, 10)
                            .firstOrNull { it.timestamp >= attempt }
                        if (exit != null) {
                            val reason = when (exit.reason) {
                                ApplicationExitInfo.REASON_CRASH -> "JAVA_CRASH"
                                ApplicationExitInfo.REASON_CRASH_NATIVE -> "NATIVE_CRASH"
                                ApplicationExitInfo.REASON_ANR -> "ANR"
                                ApplicationExitInfo.REASON_LOW_MEMORY -> "LOW_MEMORY"
                                ApplicationExitInfo.REASON_USER_REQUESTED -> "USER_REQUESTED"
                                ApplicationExitInfo.REASON_EXIT_SELF -> "NORMAL_EXIT"
                                else -> "OUTRO_${exit.reason}"
                            }
                            state["lastExitReason"] = reason
                            state["lastExitAtMs"] = exit.timestamp
                            state["lastExitStatus"] = exit.status
                            // Nao exporta description/tombstone: pode conter URL/senha.
                        }
                    }
                    result.success(state)
                } catch (error: Throwable) {
                    result.error("rtsp_diagnostics", error.message, null)
                }
            }
            "appVersionInfo" -> {
                try {
                    @Suppress("DEPRECATION")
                    val info = packageManager.getPackageInfo(packageName, 0)
                    val versionCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                        info.longVersionCode
                    } else {
                        @Suppress("DEPRECATION")
                        info.versionCode.toLong()
                    }
                    result.success(mapOf(
                        "versionName" to (info.versionName ?: ""),
                        "versionCode" to versionCode,
                    ))
                } catch (error: Throwable) {
                    result.error("app_version", error.message, null)
                }
            }
            "protectSecret" -> {
                try {
                    result.success(protectSecret(call.argument<String>("value") ?: ""))
                } catch (error: Throwable) {
                    result.error("keystore_encrypt", error.message, null)
                }
            }
            "unprotectSecret" -> {
                try {
                    result.success(unprotectSecret(call.argument<String>("value") ?: ""))
                } catch (error: Throwable) {
                    result.error("keystore_decrypt", error.message, null)
                }
            }
            "geminiModel" -> {
                result.success(getSharedPreferences("uaisentinela_gemini_private", Context.MODE_PRIVATE)
                    .getString("model", "gemini-3.5-flash-lite"))
            }
            "saveGeminiModel" -> {
                val model = call.argument<String>("value").orEmpty()
                if (model != "gemini-3.5-flash-lite" && model != "gemini-3.8-flash") {
                    result.error("invalid_model", "Modelo indisponível.", null)
                } else {
                    val ok = getSharedPreferences("uaisentinela_gemini_private", Context.MODE_PRIVATE)
                        .edit().putString("model", model).commit()
                    if (ok) result.success(model) else result.error("save_model", "Não foi possível salvar.", null)
                }
            }
            "geminiKeyStatus" -> {
                try {
                    result.success(geminiKeyStatus())
                } catch (error: Throwable) {
                    result.error("gemini_key_status", "Não foi possível consultar a chave.", null)
                }
            }
            "saveGeminiApiKey" -> {
                try {
                    val value = call.argument<String>("value")?.trim().orEmpty()
                    if (value.isNotEmpty() && (value.length > 4096 || value.any { it.isWhitespace() })) {
                        result.error("invalid_key", "Formato de chave inválido.", null)
                    } else {
                        saveGeminiApiKey(value)
                        result.success(geminiKeyStatus())
                    }
                } catch (error: Throwable) {
                    result.error("gemini_key_save", "Não foi possível salvar a chave.", null)
                }
            }
            "revealGeminiApiKey" -> {
                try {
                    result.success(readGeminiApiKey())
                } catch (error: Throwable) {
                    result.error("gemini_key_read", "Não foi possível ler a chave.", null)
                }
            }
            "partnerApiKeyStatus" -> {
                try {
                    val provider = partnerProvider(call.argument<String>("provider"))
                    result.success(partnerApiKeyStatus(provider))
                } catch (_: IllegalArgumentException) {
                    result.error("invalid_provider", "Provedor desconhecido.", null)
                } catch (_: Throwable) {
                    result.error("partner_key_status", "Não foi possível consultar a chave.", null)
                }
            }
            "savePartnerApiKey" -> {
                try {
                    val provider = partnerProvider(call.argument<String>("provider"))
                    val value = call.argument<String>("value")?.trim().orEmpty()
                    if (value.isNotEmpty() && (value.length > 4096 || value.any { it.isWhitespace() })) {
                        result.error("invalid_key", "Chave inválida: espaços ou tamanho excessivo.", null)
                    } else {
                        savePartnerApiKey(provider, value)
                        result.success(partnerApiKeyStatus(provider))
                    }
                } catch (_: IllegalArgumentException) {
                    result.error("invalid_provider", "Provedor desconhecido.", null)
                } catch (_: Throwable) {
                    result.error("partner_key_save", "Não foi possível salvar a chave.", null)
                }
            }
            "revealPartnerApiKey" -> {
                try {
                    val provider = partnerProvider(call.argument<String>("provider"))
                    result.success(readPartnerApiKey(provider))
                } catch (_: IllegalArgumentException) {
                    result.error("invalid_provider", "Provedor desconhecido.", null)
                } catch (_: Throwable) {
                    result.error("partner_key_read", "Não foi possível ler a chave.", null)
                }
            }
            "googleMapsKeyStatus" -> {
                try {
                    result.success(googleMapsKeyStatus())
                } catch (error: Throwable) {
                    result.error("google_maps_key_status", error.message, null)
                }
            }
            "setGoogleMapsApiKey" -> {
                try {
                    val value = call.argument<String>("value")?.trim().orEmpty()
                    saveGoogleMapsKey(value)
                    result.success(googleMapsKeyStatus())
                } catch (error: Throwable) {
                    result.error("google_maps_key_save", error.message, null)
                }
            }
            "revealGoogleMapsApiKey" -> {
                try {
                    result.success(readUserGoogleMapsKey())
                } catch (error: Throwable) {
                    result.error("google_maps_key_reveal", error.message, null)
                }
            }
            "requestCameraPermission" -> requestCameraPermission(result)
            "cameraPermissionStatus" -> result.success(cameraPermissionStatus())
            "openAppSettings" -> {
                openAppSettings()
                result.success(true)
            }
            "openExternalUrl" -> {
                val value = call.argument<String>("url")?.trim().orEmpty()
                try {
                    val uri = Uri.parse(value)
                    if (uri.scheme != "https" && uri.scheme != "http") {
                        result.success(false)
                    } else {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                        result.success(true)
                    }
                } catch (error: Throwable) {
                    result.error("open_external_url", error.message, null)
                }
            }
            "onboardingCompleted" -> result.success(onboardingCompleted())
            "apiSetupPending" -> result.success(apiSetupPending())
            "markPermissionsReviewed" -> result.success(markPermissionsReviewed())
            "markOnboardingCompleted" -> result.success(markOnboardingCompleted())
            "publishCameraMedia" -> {
                val path = call.argument<String>("path").orEmpty()
                val fileName = call.argument<String>("fileName").orEmpty()
                val mimeType = call.argument<String>("mimeType").orEmpty()
                try {
                    result.success(publishCameraMedia(path, fileName, mimeType))
                } catch (error: Throwable) {
                    result.error("publish_camera_media", error.message, null)
                }
            }
            "saveBytesToDownloads" -> {
                val fileName = call.argument<String>("fileName") ?: "uaisentinela_relatorio.bin"
                val mimeType = call.argument<String>("mimeType") ?: "application/octet-stream"
                val bytes = call.argument<ByteArray>("bytes") ?: byteArrayOf()
                try {
                    result.success(saveBytesToDownloads(fileName, mimeType, bytes))
                } catch (error: Throwable) {
                    result.error("save_downloads", error.message, null)
                }
            }
            "saveBytesWithPicker" -> {
                val fileName = call.argument<String>("fileName") ?: "uaisentinela_relatorio.bin"
                val mimeType = call.argument<String>("mimeType") ?: "application/octet-stream"
                val bytes = call.argument<ByteArray>("bytes") ?: byteArrayOf()
                beginDocumentSave(fileName, mimeType, bytes, result)
            }
            "pickOfflineMapPackage" -> beginOfflineMapImport(result)
            "encryptApiArchive" -> {
                try {
                    val payload = call.argument<String>("payload").orEmpty()
                    val password = call.argument<String>("password").orEmpty()
                    result.success(encryptApiArchive(payload, password))
                } catch (_: Throwable) {
                    result.error("api_archive_encrypt", "Não foi possível proteger o arquivo.", null)
                }
            }
            "decryptApiArchive" -> {
                try {
                    val bytes = call.argument<ByteArray>("bytes") ?: byteArrayOf()
                    val password = call.argument<String>("password").orEmpty()
                    result.success(decryptApiArchive(bytes, password))
                } catch (_: Throwable) {
                    result.error("api_archive_decrypt", "Senha incorreta ou arquivo inválido.", null)
                }
            }
            "pickApiArchive" -> beginApiArchiveImport(result)
            "requestNotificationPermission" -> requestNotificationPermission(result)
            "notificationsAllowed" -> result.success(notificationsAllowed())
            "localNetworkPermissionStatus" -> result.success(localNetworkPermissionStatus())
            "requestLocalNetworkPermission" -> requestLocalNetworkPermission(result)
            "playCustomAlertAudio" -> {
                val slot = call.argument<String>("slot") ?: ""
                val normalized = normalizeAudioSlot(slot)
                alertAudio.play(normalized, findAudioOverride(normalized),
                    call.argument<Int>("priority") ?: 0,
                    call.argument<Number>("capturedAtMs")?.toLong(), result)
            }
            "stopAlertAudio" -> { alertAudio.stop(); result.success(true) }
            "audioDiagnostics" -> result.success(alertAudio.diagnostics())
            "networkUsageSnapshot" -> result.success(networkUsageSnapshot())
            "setMonitorFullscreen" -> {
                monitorFullscreen = call.argument<Boolean>("enabled") ?: false
                MonitorSystemUi.apply(window, monitorFullscreen)
                result.success(true)
            }
            "audioOverrideSlots" -> result.success(listAudioOverrideSlots())
            "importAudioOverride" -> {
                val slot = normalizeAudioSlot(call.argument<String>("slot") ?: "")
                if (slot.isBlank()) result.success(false) else beginAudioImport(slot, result)
            }
            "removeAudioOverride" -> {
                val slot = normalizeAudioSlot(call.argument<String>("slot") ?: "")
                result.success(slot.isNotBlank() && removeAudioOverrides(slot))
            }
            "removeAllAudioOverrides" -> result.success(removeAllAudioOverrides())
            "startAudioRecording" -> {
                val slot = normalizeAudioSlot(call.argument<String>("slot") ?: "")
                if (slot.isBlank()) result.success(false) else requestOrStartAudioRecording(slot, result)
            }
            "stopAudioRecording" -> result.success(stopAudioRecording(call.argument<Boolean>("save") ?: true))
            "showAlertNotification" -> {
                try {
                    showAlertNotification(
                        title = call.argument<String>("title") ?: "Uai Sentinela",
                        message = call.argument<String>("message") ?: "Alerta detectado.",
                        notificationEnabled = call.argument<Boolean>("notification") ?: true,
                        sound = call.argument<Boolean>("sound") ?: false,
                        vibration = call.argument<Boolean>("vibration") ?: false,
                    )
                    result.success(true)
                } catch (error: Throwable) {
                    result.error("notification", error.message, null)
                }
            }
            "systemHealth" -> result.success(readSystemHealth())
            "myPhoneTelemetryCrypto" -> {
                try {
                    val key = requireNotNull(call.argument<String>("key"))
                    val value = requireNotNull(call.argument<String>("value"))
                    val direction = requireNotNull(call.argument<String>("direction"))
                    val crypto = alsistemas.uaisentinela.meucelular.TelemetryCrypto
                    val output = when (call.argument<String>("operation")) {
                        "seal" -> crypto.seal(key, value, direction)
                        "open" -> crypto.open(key, value, direction)
                        else -> error("Operação inválida")
                    }
                    result.success(output)
                } catch (_: Exception) {
                    result.error("telemetry_crypto", "Mensagem de telemetria inválida", null)
                }
            }
            "myPhoneShareStatus" -> result.success(alsistemas.uaisentinela.meucelular.BatteryShareService.pair)
            "myPhoneSharePosition" -> {
                try {
                    val service = alsistemas.uaisentinela.meucelular.BatteryShareService
                    val key = requireNotNull(call.argument<String>("key"))
                    result.success(service.publishPosition(key,
                        requireNotNull(call.argument<Number>("latitude")).toDouble(),
                        requireNotNull(call.argument<Number>("longitude")).toDouble(),
                        requireNotNull(call.argument<Number>("accuracyM")).toDouble(),
                        requireNotNull(call.argument<Number>("updatedMs")).toLong()))
                } catch (_: Exception) { result.success(false) }
            }
            "myPhoneClearPosition" -> result.success(alsistemas.uaisentinela.meucelular.BatteryShareService.clearPosition(call.argument<String>("key") ?: ""))
            "myPhoneShareStart" -> {
                try {
                    val host = requireNotNull(call.argument<String>("host"))
                    val notifications = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    if (!notifications.areNotificationsEnabled()) result.success(false)
                    else {
                        startForegroundService(Intent(this, alsistemas.uaisentinela.meucelular.BatteryShareService::class.java)
                            .putExtra(alsistemas.uaisentinela.meucelular.BatteryShareService.HOST, host))
                        result.success(true)
                    }
                } catch (_: Exception) { result.success(false) }
            }
            "myPhoneShareStop" -> {
                stopService(Intent(this, alsistemas.uaisentinela.meucelular.BatteryShareService::class.java))
                result.success(true)
            }
            "myPhoneAlertSettings", "myPhoneSetAlertSettings" -> {
                try {
                    val prefs = getSharedPreferences("my_phone_alert_settings", Context.MODE_PRIVATE)
                    if (call.method == "myPhoneAlertSettings") result.success(mapOf("low" to prefs.getInt("low", 15), "hot" to prefs.getInt("hot", 45)))
                    else {
                        val low = requireNotNull(call.argument<Int>("low")); val hot = requireNotNull(call.argument<Int>("hot"))
                        require(low in 5..40 && hot in 35..60)
                        result.success(prefs.edit().putInt("low", low).putInt("hot", hot).commit())
                    }
                } catch (_: Exception) { result.success(false) }
            }
            "myPhoneExportEnergy" -> {
                try {
                    val format = requireNotNull(call.argument<String>("format"))
                    val content = requireNotNull(call.argument<String>("text"))
                    require(format in listOf("csv", "json") && content.toByteArray(Charsets.UTF_8).size <= 500_000)
                    val dir = File(cacheDir, "energy_exports").apply { mkdirs() }
                    dir.listFiles().orEmpty().sortedByDescending { it.lastModified() }.drop(9).forEach { it.delete() }
                    val file = File(dir, "UaiSentinela-energia-${java.util.UUID.randomUUID()}.$format")
                    file.writeText(content, Charsets.UTF_8)
                    val uri = androidx.core.content.FileProvider.getUriForFile(this, "$packageName.updates", file)
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = if (format == "csv") "text/csv" else "application/json"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        clipData = android.content.ClipData.newRawUri("Relatório de energia", uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(share, "Exportar relatório de energia"))
                    result.success(true)
                } catch (_: Exception) { result.success(false) }
            }
            "myPhoneWatchStatus" -> result.success(BatteryWatchService.active)
            "myPhoneWatchDetails" -> result.success(BatteryWatchService.status(this))
            "myPhoneTestStatus" -> result.success(BatteryWatchService.activeTestId)
            "myPhoneTestStart" -> {
                try {
                    val kind = call.argument<String>("kind")
                    val minutes = call.argument<Int>("minutes") ?: 0
                    val notifications = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    if (BatteryWatchService.active || BatteryWatchService.requested(this) || kind !in listOf("Solar", "Elétrico", "Descarga", "Livre", "Power Bank") ||
                        minutes !in listOf(0,5,6,8,10,15,20,25,30,60,120) || !notifications.areNotificationsEnabled()) result.success(false)
                    else {
                        startForegroundService(Intent(this, BatteryWatchService::class.java).putExtra("testKind", kind).putExtra("testMinutes", minutes).putExtra("testEquipment", call.argument<String>("equipment")?.take(80)))
                        result.success(true)
                    }
                } catch (_: Exception) { result.success(false) }
            }
            "myPhoneEnergyLog", "myPhoneTestList", "myPhoneTestDetails", "myPhoneClearEnergyLog" -> {
                try {
                    val archive = alsistemas.uaisentinela.meucelular.BatteryArchive
                    when (call.method) {
                        "myPhoneEnergyLog" -> result.success(archive.log(this))
                        "myPhoneTestList" -> result.success(archive.list(this))
                        "myPhoneTestDetails" -> result.success(archive.details(this, requireNotNull(call.argument<String>("id"))))
                        else -> { archive.clearLog(this); result.success(true) }
                    }
                } catch (_: Exception) { result.error("energy_archive", "Histórico indisponível", null) }
            }
            "myPhoneWatchStart" -> result.success(BatteryWatchService.requestStart(this))
            "myPhoneWatchStop" -> result.success(BatteryWatchService.requestStop(this))
            "myPhoneBattery" -> {
                try { result.success(BatteryReader.snapshot(this)) }
                catch (error: Exception) { result.error("battery_read", "Leitura da bateria indisponível", null) }
            }
            "setBikeScreenBrightness" -> {
                val value = call.argument<Number>("value")?.toFloat()
                setBikeScreenBrightness(value)
                result.success(true)
            }
            "shareText" -> {
                val subject = call.argument<String>("subject") ?: "Uai Sentinela - Diagnóstico"
                val text = call.argument<String>("text") ?: ""
                try {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    startActivity(Intent.createChooser(shareIntent, "Compartilhar diagnóstico"))
                    result.success(true)
                } catch (error: Throwable) {
                    result.error("share_text", error.message, null)
                }
            }
            "encodeMp4" -> {
                Thread {
                    try {
                        val outputPath = call.argument<String>("outputPath") ?: error("outputPath ausente")
                        val fps = call.argument<Int>("fps") ?: 2
                        @Suppress("UNCHECKED_CAST")
                        val frames = call.argument<List<Map<String, Any?>>>("frames") ?: emptyList()
                        val ok = encodeMp4(outputPath, frames, fps)
                        runOnUiThread { result.success(ok) }
                    } catch (error: Throwable) {
                        runOnUiThread { result.error("mp4_encoder", error.message, null) }
                    }
                }.start()
            }
            else -> result.notImplemented()
        }
    }

    private fun localNetworkPermissionName(): String? {
        if (Build.VERSION.SDK_INT >= 37) return "android.permission.ACCESS_LOCAL_NETWORK"
        if (Build.VERSION.SDK_INT >= 36) return Manifest.permission.NEARBY_WIFI_DEVICES
        return null
    }

    private fun localNetworkPermissionStatus(): Map<String, Any> {
        val permission = localNetworkPermissionName()
        val required = Build.VERSION.SDK_INT >= 36
        if (permission == null) {
            return mapOf(
                "required" to false,
                "granted" to true,
                "canRequest" to false,
            )
        }
        val granted = checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
        return mapOf(
            "required" to required,
            "granted" to granted,
            "canRequest" to (!granted && !localNetworkPermissionRequestInFlight),
        )
    }

    private fun requestLocalNetworkPermission(result: MethodChannel.Result) {
        val permission = localNetworkPermissionName()
        if (permission == null) {
            result.success(true)
            return
        }
        if (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) {
            result.success(true)
            return
        }
        if (localNetworkPermissionRequestInFlight) {
            result.success(false)
            return
        }
        localNetworkPermissionRequestInFlight = true
        pendingLocalNetworkPermission = result
        requestPermissions(arrayOf(permission), localNetworkPermissionRequestCode)
    }

    private fun requestNotificationPermission(result: MethodChannel.Result) {
        if (Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            result.success(true)
            return
        }
        if (pendingNotificationPermission != null) {
            result.success(false)
            return
        }
        pendingNotificationPermission = result
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), notificationPermissionRequestCode)
    }

    private fun requestCameraPermission(result: MethodChannel.Result) {
        if (!packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            result.success(false)
            return
        }
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            markCameraPermissionPrompted()
            result.success(true)
            return
        }
        if (cameraPermissionRequestInFlight) {
            if (pendingCameraPermission == null) {
                pendingCameraPermission = result
            } else {
                result.success(false)
            }
            return
        }
        markCameraPermissionPrompted()
        cameraPermissionRequestInFlight = true
        pendingCameraPermission = result
        requestPermissions(arrayOf(Manifest.permission.CAMERA), cameraPermissionRequestCode)
    }

    private fun markCameraPermissionPrompted() {
        getSharedPreferences("runtime_permission_state", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("camera_prompted", true)
            .apply()
    }

    private fun cameraPermissionStatus(): Map<String, Any> {
        val granted = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val prompted = getSharedPreferences("runtime_permission_state", Context.MODE_PRIVATE)
            .getBoolean("camera_prompted", false)
        val showRationale = !granted && shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)
        return mapOf(
            "granted" to granted,
            "prompted" to prompted,
            "showRationale" to showRationale,
            "canRequest" to (!granted && (!prompted || showRationale)),
        )
    }

    private fun openAppSettings() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
        })
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == notificationPermissionRequestCode) {
            pendingNotificationPermission?.success(grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED)
            pendingNotificationPermission = null
            return
        }
        if (requestCode == cameraPermissionRequestCode) {
            cameraPermissionRequestInFlight = false
            pendingCameraPermission?.success(grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED)
            pendingCameraPermission = null
            return
        }
        if (requestCode == localNetworkPermissionRequestCode) {
            localNetworkPermissionRequestInFlight = false
            pendingLocalNetworkPermission?.success(grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED)
            pendingLocalNetworkPermission = null
            return
        }
        if (requestCode == recordAudioPermissionRequestCode) {
            val pending = pendingRecordingPermissionResult
            val slot = pendingRecordingPermissionSlot
            pendingRecordingPermissionResult = null
            pendingRecordingPermissionSlot = null
            if (pending != null) {
                if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED && !slot.isNullOrBlank()) {
                    pending.success(startAudioRecordingInternal(slot))
                } else {
                    pending.success(false)
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == settingsBackupRequestCode) {
            val pending = pendingSettingsBackupResult ?: return
            pendingSettingsBackupResult = null
            val uri = data?.data
            if (resultCode != Activity.RESULT_OK || uri == null) { pending.success(null); return }
            Thread {
                val bytes = runCatching {
                    val buffer = ByteArrayOutputStream()
                    contentResolver.openInputStream(uri)?.use { input ->
                        val chunk = ByteArray(8192)
                        while (true) {
                            val count = input.read(chunk)
                            if (count < 0) break
                            require(buffer.size() + count <= 2 * 1024 * 1024)
                            buffer.write(chunk, 0, count)
                        }
                    } ?: error("Arquivo inacessível")
                    buffer.toByteArray()
                }.getOrNull()
                runOnUiThread {
                    if (bytes == null) pending.error("settings_backup_read", "Arquivo inacessível ou maior que 2 MiB.", null)
                    else pending.success(bytes)
                }
            }.start()
            return
        }
        if (requestCode == apiArchiveImportRequestCode) {
            val pending = pendingApiArchiveResult
            pendingApiArchiveResult = null
            if (pending == null) return
            val uri = data?.data
            if (resultCode != Activity.RESULT_OK || uri == null) {
                pending.success(null)
                return
            }
            try {
                val buffer = ByteArrayOutputStream()
                contentResolver.openInputStream(uri)?.use { input ->
                    val chunk = ByteArray(4096)
                    while (true) {
                        val size = input.read(chunk)
                        if (size < 0) break
                        require(buffer.size() + size <= 65536) { "Arquivo grande demais" }
                        buffer.write(chunk, 0, size)
                    }
                } ?: throw IllegalStateException("Arquivo inacessível")
                val bytes = buffer.toByteArray()
                require(bytes.isNotEmpty()) { "Arquivo vazio/inválido" }
                pending.success(bytes)
            } catch (_: Throwable) {
                pending.error("api_archive_read", "Não foi possível ler o arquivo de APIs (máximo 64 KiB).", null)
            }
            return
        }
        if (requestCode == audioImportRequestCode) {
            val pending = pendingAudioImportResult
            val slot = pendingAudioImportSlot
            pendingAudioImportResult = null
            pendingAudioImportSlot = null
            if (pending == null) return
            if (resultCode != Activity.RESULT_OK || data?.data == null || slot.isNullOrBlank()) {
                pending.success(false)
                return
            }
            pending.success(copyAudioOverride(slot, data.data!!))
            return
        }
        if (requestCode == offlineMapImportRequestCode) {
            val pending = pendingOfflineMapImportResult
            pendingOfflineMapImportResult = null
            if (pending == null) return
            val uri = data?.data
            if (resultCode != Activity.RESULT_OK || uri == null) {
                pending.success(null)
                return
            }
            Thread {
                val payload = copyOfflineMapToCache(uri)
                runOnUiThread {
                    if (payload == null) {
                        pending.error("offline_map_import", "Não foi possível importar o pacote MBTiles.", null)
                    } else {
                        pending.success(payload)
                    }
                }
            }.start()
            return
        }
        if (requestCode == documentSaveRequestCode) {
            val pending = pendingDocumentSaveResult
            val bytes = pendingDocumentBytes
            pendingDocumentSaveResult = null
            pendingDocumentBytes = null
            pendingDocumentMimeType = null
            if (pending == null) return
            val uri = data?.data
            if (resultCode != Activity.RESULT_OK || uri == null || bytes == null) {
                pending.success(null)
                return
            }
            try {
                contentResolver.openOutputStream(uri, "w")?.use { output ->
                    output.write(bytes)
                    output.flush()
                } ?: error("Não foi possível abrir o destino escolhido.")
                pending.success(uri.toString())
            } catch (error: Throwable) {
                pending.error("save_document", error.message, null)
            }
        }
    }

    private fun onboardingMarkerFile(): File = File(noBackupFilesDir, "access_guide_completed_v2")

    private fun apiSetupMarkerFile(): File = File(noBackupFilesDir, "api_setup_pending_v1")

    private fun onboardingCompleted(): Boolean = onboardingMarkerFile().exists()

    // Marcador sem credenciais. Mantém a etapa de APIs ao reabrir o app.
    private fun apiSetupPending(): Boolean =
        !onboardingCompleted() && apiSetupMarkerFile().exists()

    private fun markPermissionsReviewed(): Boolean = try {
        val marker = apiSetupMarkerFile()
        marker.parentFile?.mkdirs()
        marker.writeText("pending")
        marker.exists()
    } catch (_: Throwable) {
        false
    }

    private fun markOnboardingCompleted(): Boolean = try {
        val marker = onboardingMarkerFile()
        marker.parentFile?.mkdirs()
        marker.writeText("completed")
        val complete = marker.exists()
        if (complete) apiSetupMarkerFile().delete()
        complete
    } catch (_: Throwable) {
        false
    }

    // Android 10+ (minSdk 29): MediaStore publica na galeria sem permissões
    // de armazenamento e sem carregar grandes gravações na memória do Flutter.
    private fun publishCameraMedia(path: String, fileName: String, mimeType: String): String {
        val isImage = mimeType == "image/jpeg" || mimeType == "image/png" ||
            mimeType == "image/webp"
        val isVideo = mimeType == "video/mp4" || mimeType == "video/webm" ||
            mimeType == "video/3gpp"
        require(isImage || isVideo) { "Formato de mídia não suportado na galeria." }
        val name = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        require(name.isNotBlank() && name != "." && name != "..") { "Nome inválido." }
        val root = File(applicationInfo.dataDir).canonicalFile
        val file = File(path).canonicalFile
        require(file.path.startsWith(root.path + File.separator) && file.isFile) {
            "Arquivo fora do armazenamento privado do aplicativo."
        }
        val folder = if (isImage) Environment.DIRECTORY_PICTURES else Environment.DIRECTORY_MOVIES
        val mediaUri = if (isImage) MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            else MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, folder + File.separator + "UaiSentinela")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = contentResolver.insert(mediaUri, values)
            ?: error("Android não conseguiu criar a mídia.")
        try {
            contentResolver.openOutputStream(uri, "w")?.use { output ->
                file.inputStream().use { input -> input.copyTo(output, 64 * 1024) }
            } ?: error("Falha ao gravar a mídia.")
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            contentResolver.update(uri, values, null, null)
            return "$folder/UaiSentinela/$name"
        } catch (error: Throwable) {
            contentResolver.delete(uri, null, null)
            throw error
        }
    }

    private fun saveBytesToDownloads(
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
    ): String {
        require(bytes.isNotEmpty()) { "Arquivo vazio." }
        val resolver = contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(
                MediaStore.Downloads.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + File.separator + "UaiSentinela",
            )
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("Android não criou o arquivo em Downloads.")
        try {
            resolver.openOutputStream(uri, "w")?.use { output ->
                output.write(bytes)
                output.flush()
            } ?: error("Não foi possível gravar em Downloads.")
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return "Downloads/UaiSentinela/$fileName"
        } catch (error: Throwable) {
            resolver.delete(uri, null, null)
            throw error
        }
    }

    private fun beginDocumentSave(
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        result: MethodChannel.Result,
    ) {
        if (pendingDocumentSaveResult != null || bytes.isEmpty()) {
            result.success(null)
            return
        }
        pendingDocumentSaveResult = result
        pendingDocumentBytes = bytes
        pendingDocumentMimeType = mimeType
        try {
            startActivityForResult(
                Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = mimeType
                    putExtra(Intent.EXTRA_TITLE, fileName)
                },
                documentSaveRequestCode,
            )
        } catch (error: Throwable) {
            pendingDocumentSaveResult = null
            pendingDocumentBytes = null
            pendingDocumentMimeType = null
            result.error("save_document", error.message, null)
        }
    }

    private fun notificationsAllowed(): Boolean {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false
        return (getSystemService(NotificationManager::class.java)).areNotificationsEnabled()
    }


    private fun normalizeAudioSlot(raw: String): String =
        raw.lowercase().replace(Regex("[^a-z0-9_]"), "")

    private fun audioOverrideDirectory(): File = File(filesDir, "audio_overrides").also { it.mkdirs() }

    private fun listAudioOverrideSlots(): List<String> =
        audioOverrideDirectory().listFiles()
            ?.filter { it.isFile && !it.name.startsWith(".") }
            ?.map { it.name.substringBeforeLast('.') }
            ?.filter { it.isNotBlank() }
            ?.distinct()
            ?.sorted()
            ?: emptyList()

    private fun findAudioOverride(slot: String): File? {
        val normalized = normalizeAudioSlot(slot)
        if (normalized.isBlank()) return null
        return audioOverrideDirectory().listFiles()
            ?.firstOrNull { file ->
                file.isFile && !file.name.startsWith(".") && file.name.substringBeforeLast('.') == normalized
            }
    }

    private fun removeAudioOverrides(slot: String): Boolean {
        val normalized = normalizeAudioSlot(slot)
        if (normalized.isBlank()) return false
        var found = false
        var ok = true
        audioOverrideDirectory().listFiles()?.forEach { file ->
            if (file.isFile && !file.name.startsWith(".") && file.name.substringBeforeLast('.') == normalized) {
                found = true
                if (!file.delete()) ok = false
            }
        }
        return found && ok
    }

    private fun removeAllAudioOverrides(): Boolean {
        var ok = true
        audioOverrideDirectory().listFiles()?.forEach { file ->
            if (file.isFile && !file.name.startsWith(".")) {
                if (!file.delete()) ok = false
            }
        }
        return ok
    }

    // Backup portável: AES-256-GCM com senha derivada por PBKDF2-HMAC-SHA256.
    // Arquivo: magic(8) + salt(16) + nonce(12) + ciphertext autenticado.
    // NÃO usa a chave Android Keystore: o arquivo deve abrir em outro aparelho.
    private val apiArchiveMagic = "VIGAAPI1".toByteArray(Charsets.US_ASCII)
    private val apiArchiveIterations = 210_000

    private fun apiArchiveKey(password: String, salt: ByteArray): SecretKeySpec {
        require(password.length in 10..256) { "Senha fora do limite" }
        val spec = PBEKeySpec(password.toCharArray(), salt, apiArchiveIterations, 256)
        return try {
            val material = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded
            try { SecretKeySpec(material, "AES") }
            finally { material.fill(0) }
        } finally { spec.clearPassword() }
    }

    private fun encryptApiArchive(payload: String, password: String): ByteArray {
        val plain = payload.toByteArray(Charsets.UTF_8)
        require(plain.size in 2..16384) { "Dados fora do limite" }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val nonce = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val header = apiArchiveMagic + salt + nonce
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, apiArchiveKey(password, salt),
            GCMParameterSpec(128, nonce))
        cipher.updateAAD(header)
        return header + cipher.doFinal(plain)
    }

    private fun decryptApiArchive(bytes: ByteArray, password: String): String {
        require(bytes.size in 53..65536 &&
            bytes.copyOfRange(0, 8).contentEquals(apiArchiveMagic)) { "Formato inválido" }
        val header = bytes.copyOfRange(0, 36)
        val salt = bytes.copyOfRange(8, 24)
        val nonce = bytes.copyOfRange(24, 36)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, apiArchiveKey(password, salt),
            GCMParameterSpec(128, nonce))
        cipher.updateAAD(header)
        val plain = cipher.doFinal(bytes.copyOfRange(36, bytes.size))
        require(plain.size <= 16384) { "Conteúdo fora do limite" }
        return String(plain, Charsets.UTF_8)
    }

    private fun beginApiArchiveImport(result: MethodChannel.Result) {
        if (pendingApiArchiveResult != null) {
            result.error("api_archive_busy", "Seleção já em andamento.", null)
            return
        }
        pendingApiArchiveResult = result
        try {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }, apiArchiveImportRequestCode)
        } catch (_: Throwable) {
            pendingApiArchiveResult = null
            result.error("api_archive_picker", "Não foi possível selecionar o arquivo.", null)
        }
    }

    private fun beginOfflineMapImport(result: MethodChannel.Result) {
        if (pendingOfflineMapImportResult != null) {
            result.success(null)
            return
        }
        pendingOfflineMapImportResult = result
        try {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                    "application/octet-stream",
                    "application/vnd.sqlite3",
                    "application/x-sqlite3",
                    "*/*",
                ))
            }, offlineMapImportRequestCode)
        } catch (_: Throwable) {
            pendingOfflineMapImportResult = null
            result.success(null)
        }
    }

    private fun copyOfflineMapToCache(uri: Uri): Map<String, Any>? {
        return try {
            var displayName: String? = null
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) displayName = cursor.getString(index)
                }
            }
            val normalizedName = displayName?.takeIf { it.isNotBlank() } ?: "mapa_offline.mbtiles"
            val target = File(cacheDir, "offline_map_import_${System.currentTimeMillis()}.mbtiles")
            contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            if (!target.exists() || target.length() <= 0L) {
                target.delete()
                return null
            }
            mapOf(
                "path" to target.absolutePath,
                "name" to normalizedName,
                "sizeBytes" to target.length(),
            )
        } catch (_: Throwable) {
            null
        }
    }

    private fun beginAudioImport(slot: String, result: MethodChannel.Result) {
        if (pendingAudioImportResult != null) {
            result.success(false)
            return
        }
        pendingAudioImportResult = result
        pendingAudioImportSlot = slot
        try {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "audio/*"
            }, audioImportRequestCode)
        } catch (_: Throwable) {
            pendingAudioImportResult = null
            pendingAudioImportSlot = null
            result.success(false)
        }
    }

    private fun copyAudioOverride(slot: String, uri: Uri): Boolean {
        return try {
            val resolver = contentResolver
            val mime = resolver.getType(uri)
            val mimeExtension = mime?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
            val pathExtension = uri.lastPathSegment?.substringAfterLast('.', "")?.lowercase()
            val supported = setOf("wav", "mp3", "ogg", "m4a", "aac", "mp4")
            val extension = listOfNotNull(mimeExtension?.lowercase(), pathExtension)
                .firstOrNull { it in supported }
                ?: "m4a"
            val directory = audioOverrideDirectory()
            val temporary = File(directory, ".import_${slot}.tmp")
            resolver.openInputStream(uri)?.use { input ->
                temporary.outputStream().use { output -> input.copyTo(output) }
            } ?: return false
            if (temporary.length() <= 0L) {
                temporary.delete()
                return false
            }
            removeAudioOverrides(slot)
            val target = File(directory, "$slot.$extension")
            if (target.exists()) target.delete()
            if (!temporary.renameTo(target)) {
                temporary.copyTo(target, overwrite = true)
                temporary.delete()
            }
            target.exists() && target.length() > 0L
        } catch (_: Throwable) {
            false
        }
    }

    private fun requestOrStartAudioRecording(slot: String, result: MethodChannel.Result) {
        if (audioRecorder != null || pendingRecordingPermissionResult != null) {
            result.success(false)
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            result.success(startAudioRecordingInternal(slot))
            return
        }
        pendingRecordingPermissionResult = result
        pendingRecordingPermissionSlot = slot
        requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), recordAudioPermissionRequestCode)
    }

    @Suppress("DEPRECATION")
    private fun startAudioRecordingInternal(slot: String): Boolean {
        if (audioRecorder != null) return false
        val normalized = normalizeAudioSlot(slot)
        if (normalized.isBlank()) return false
        val directory = audioOverrideDirectory()
        val temporary = File(directory, ".recording_${normalized}.m4a")
        if (temporary.exists()) temporary.delete()
        return try {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                MediaRecorder()
            }
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioChannels(1)
            recorder.setAudioSamplingRate(24000)
            recorder.setAudioEncodingBitRate(96000)
            recorder.setOutputFile(temporary.absolutePath)
            recorder.prepare()
            recorder.start()
            audioRecorder = recorder
            audioRecordingTempFile = temporary
            audioRecordingSlot = normalized
            true
        } catch (_: Throwable) {
            try { audioRecorder?.release() } catch (_: Throwable) {}
            audioRecorder = null
            temporary.delete()
            audioRecordingTempFile = null
            audioRecordingSlot = null
            false
        }
    }

    private fun stopAudioRecording(save: Boolean): Boolean {
        val recorder = audioRecorder ?: return false
        val temporary = audioRecordingTempFile
        val slot = audioRecordingSlot
        var stopped = false
        try {
            recorder.stop()
            stopped = true
        } catch (_: Throwable) {
            stopped = false
        } finally {
            try { recorder.release() } catch (_: Throwable) {}
            audioRecorder = null
            audioRecordingTempFile = null
            audioRecordingSlot = null
        }
        if (!save || !stopped || temporary == null || slot.isNullOrBlank() || temporary.length() <= 0L) {
            temporary?.delete()
            return !save && stopped
        }
        return try {
            removeAudioOverrides(slot)
            val target = File(audioOverrideDirectory(), "$slot.m4a")
            if (target.exists()) target.delete()
            if (!temporary.renameTo(target)) {
                temporary.copyTo(target, overwrite = true)
                temporary.delete()
            }
            target.exists() && target.length() > 0L
        } catch (_: Throwable) {
            temporary.delete()
            false
        }
    }

    private fun showAlertNotification(title: String, message: String, notificationEnabled: Boolean, sound: Boolean, vibration: Boolean) {
        if (!notificationEnabled || !notificationsAllowed()) {
            playDirectAlertOutputs(sound, vibration)
            return
        }
        val manager = getSystemService(NotificationManager::class.java)
        val channelId = "monitor_alert_${if (sound) "s" else "q"}_${if (vibration) "v" else "n"}"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = if (sound || vibration) NotificationManager.IMPORTANCE_HIGH else NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, "Alertas do monitor", importance).apply {
                description = "Alertas de objetos, entrada, saída e integridade da câmera."
                enableVibration(vibration)
                if (sound) setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null) else setSound(null, null)
            }
            manager.createNotificationChannel(channel)
        }
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(this, 9001, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.presence_video_online)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_ALARM)
            .build()
        manager.notify((System.currentTimeMillis() and 0x7FFFFFFF).toInt(), notification)
    }

    private fun playDirectAlertOutputs(sound: Boolean, vibration: Boolean) {
        if (sound) {
            try {
                RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)).play()
            } catch (_: Throwable) {}
        }
        if (vibration) {
            try {
                val vibrator = if (Build.VERSION.SDK_INT >= 31) {
                    getSystemService(VibratorManager::class.java).defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getSystemService(VIBRATOR_SERVICE) as Vibrator
                }
                vibrator.vibrate(VibrationEffect.createOneShot(450, VibrationEffect.DEFAULT_AMPLITUDE))
            } catch (_: Throwable) {}
        }
    }

    private fun getSecretKey(): SecretKey {
        val alias = "uaisentinela_aes"
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    // ---- Google Maps: manifesto do APK vs. chave do usuario ----
    // O Maps SDK documenta a chave em <application> no AndroidManifest.
    // Não modificar ApplicationInfo.metaData em memória: não é uma API oficial
    // para configurar/atualizar as credenciais do Maps SDK em runtime.
    private val googleMapsMetaName = "com.google.android.geo.API_KEY"
    private val googleMapsPrefsName = "uaisentinela_google_maps"
    private val googleMapsPrefsKey = "user_key_protected"

    private fun readUserGoogleMapsKey(): String? {
        val stored = getSharedPreferences(googleMapsPrefsName, Context.MODE_PRIVATE)
            .getString(googleMapsPrefsKey, null) ?: return null
        return try {
            unprotectSecret(stored)?.trim()?.takeIf { it.isNotEmpty() }
        } catch (_: Throwable) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun captureBuildGoogleMapsKey() {
        if (googleMapsBuildKeyLoaded) return
        googleMapsBuildKeyLoaded = true
        googleMapsBuildKey = try {
            packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
                .metaData?.getString(googleMapsMetaName)?.trim()?.takeIf {
                    it.startsWith("AIza") && it.length >= 30 && it.none { char -> char.isWhitespace() }
                }
        } catch (_: Throwable) {
            null
        }
    }

    private fun saveGoogleMapsKey(value: String) {
        // Salva apenas para gerenciar/copiar a chave. A ativação do Google Maps
        // exige um NOVO APK compilado com MAPS_API_KEY configurada.
        val prefs = getSharedPreferences(googleMapsPrefsName, Context.MODE_PRIVATE)
        if (value.isEmpty()) {
            if (!prefs.edit().remove(googleMapsPrefsKey).commit()) {
                throw IllegalStateException("Falha ao remover chave Google Maps")
            }
        } else {
            if (!prefs.edit().putString(googleMapsPrefsKey, protectSecret(value)).commit()) {
                throw IllegalStateException("Falha ao salvar chave Google Maps")
            }
        }
    }

    private fun googleMapsKeyStatus(): Map<String, Any> {
        captureBuildGoogleMapsKey()
        val userKey = readUserGoogleMapsKey()
        val buildKey = googleMapsBuildKey
        val displayKey = userKey ?: buildKey
        val masked = displayKey?.let { "••••••••••••${it.takeLast(4)}" } ?: ""
        return mapOf(
            "configured" to (userKey != null || buildKey != null),
            "sdkReady" to (buildKey != null),
            "buildConfigured" to (buildKey != null),
            "userConfigured" to (userKey != null),
            "source" to when {
                userKey != null -> "user"
                buildKey != null -> "build"
                else -> "none"
            },
            "masked" to masked,
        )
    }

    // Credencial Gemini: nunca aparece em logs, backups ou metadados do APK.
    // A criptografia usa a chave AES-GCM vinculada ao Android Keystore existente.
    private val geminiPrefsName = "uaisentinela_gemini_private"
    private val geminiPrefsKey = "api_key_protected"

    private fun readGeminiApiKey(): String? {
        val encrypted = getSharedPreferences(geminiPrefsName, Context.MODE_PRIVATE)
            .getString(geminiPrefsKey, null) ?: return null
        return try {
            unprotectSecret(encrypted)?.trim()?.takeIf { it.isNotEmpty() }
        } catch (_: Throwable) {
            null
        }
    }

    private fun saveGeminiApiKey(value: String) {
        val prefs = getSharedPreferences(geminiPrefsName, Context.MODE_PRIVATE)
        if (value.isEmpty()) {
            if (!prefs.edit().remove(geminiPrefsKey).commit()) {
                throw IllegalStateException("Falha ao remover chave")
            }
        } else {
            if (!prefs.edit().putString(geminiPrefsKey, protectSecret(value)).commit()) {
                throw IllegalStateException("Falha ao salvar chave")
            }
        }
    }

    private fun geminiKeyStatus(): Map<String, Any> {
        val value = readGeminiApiKey()
        return mapOf(
            "configured" to (value != null),
            "masked" to (value?.let { "••••••••" + it.takeLast(4) } ?: ""),
        )
    }

    // Credenciais dos provedores opcionais; sem cópias em logs ou nos backups.
    private val partnerPrefsName = "uaisentinela_partner_api_private"
    private fun partnerProvider(value: String?): String = when (value) {
        "geoapify" -> "geoapify"
        "openrouteservice" -> "openrouteservice"
        else -> throw IllegalArgumentException("Provedor desconhecido")
    }

    private fun readPartnerApiKey(provider: String): String? {
        val encrypted = getSharedPreferences(partnerPrefsName, Context.MODE_PRIVATE)
            .getString(provider, null) ?: return null
        return try {
            unprotectSecret(encrypted)?.trim()?.takeIf { it.isNotEmpty() }
        } catch (_: Throwable) {
            null
        }
    }

    private fun savePartnerApiKey(provider: String, value: String) {
        val editor = getSharedPreferences(partnerPrefsName, Context.MODE_PRIVATE).edit()
        if (value.isEmpty()) editor.remove(provider)
        else editor.putString(provider, protectSecret(value))
        if (!editor.commit()) throw IllegalStateException("Falha ao salvar credencial")
    }

    private fun partnerApiKeyStatus(provider: String): Map<String, Any> {
        val value = readPartnerApiKey(provider)
        return mapOf(
            "configured" to (value != null),
            "masked" to (value?.let { "••••••••" + it.takeLast(4) } ?: ""),
        )
    }

    private fun protectSecret(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val payload = ByteArray(cipher.iv.size + encrypted.size)
        System.arraycopy(cipher.iv, 0, payload, 0, cipher.iv.size)
        System.arraycopy(encrypted, 0, payload, cipher.iv.size, encrypted.size)
        return "gcm:" + Base64.encodeToString(payload, Base64.NO_WRAP)
    }

    private fun unprotectSecret(value: String): String? {
        if (!value.startsWith("gcm:")) return null
        val payload = Base64.decode(value.substring(4), Base64.NO_WRAP)
        if (payload.size <= 12) return null
        val iv = payload.copyOfRange(0, 12)
        val encrypted = payload.copyOfRange(12, payload.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }

    private fun setBikeScreenBrightness(value: Float?) {
        val normalized = value?.coerceIn(0.01f, 1.0f)
        bikeBrightnessOverride = normalized
        runOnUiThread {
            val attributes = window.attributes
            attributes.screenBrightness = normalized ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            window.attributes = attributes
        }
    }

    private fun activeConnectionType(): String {
        return try {
            val manager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = manager.activeNetwork ?: return "Sem rede"
            val capabilities = manager.getNetworkCapabilities(network) ?: return "Sem rede"
            when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Dados móveis"
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "Bluetooth"
                else -> "Rede ativa"
            }
        } catch (_: Throwable) {
            "Indisponível"
        }
    }

    private fun networkUsageSnapshot(): Map<String, Any?> {
        val uid = applicationInfo.uid
        val received = TrafficStats.getUidRxBytes(uid)
        val sent = TrafficStats.getUidTxBytes(uid)
        return mapOf(
            "uid" to uid,
            "receivedBytes" to received.takeIf { it != TrafficStats.UNSUPPORTED.toLong() },
            "sentBytes" to sent.takeIf { it != TrafficStats.UNSUPPORTED.toLong() },
            "connection" to activeConnectionType(),
            "capturedAtMs" to System.currentTimeMillis(),
        )
    }

    private fun readSystemHealth(): Map<String, Any?> {
        val energy = BatteryReader.sharedSnapshot(this)
        val battery = energy["levelPercent"]
        val batteryCharging = energy["charging"]
        val powerSource = energy["powerSource"] ?: if (batteryCharging == true) "Carregando" else "Bateria"
        val batteryCurrentMa = energy["currentMa"]

        val processMemory = Debug.MemoryInfo().also { Debug.getMemoryInfo(it) }
        val resources = SharedDeviceResources.snapshot(this)

        val overrideBrightness = bikeBrightnessOverride
        val systemBrightness = try {
            Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS).coerceIn(0, 255)
        } catch (_: Throwable) {
            null
        }
        val brightnessPercent = overrideBrightness?.let { (it * 100f).toInt().coerceIn(1, 100) }
            ?: systemBrightness?.let { ((it / 255.0) * 100.0).toInt().coerceIn(0, 100) }
        val automaticBrightness = if (overrideBrightness != null) {
            false
        } else {
            try {
                Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE) ==
                    Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
            } catch (_: Throwable) {
                null
            }
        }
        val screenInteractive = (getSystemService(POWER_SERVICE) as PowerManager).isInteractive

        val wallNow = SystemClock.elapsedRealtime()
        val processNow = android.os.Process.getElapsedCpuTime()
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val previousWall = lastCpuWallMs
        val previousProcess = lastCpuProcessMs
        val appCpuPercent = if (previousWall != null && previousProcess != null && wallNow > previousWall) {
            val processDelta = (processNow - previousProcess).coerceAtLeast(0L)
            val wallDelta = wallNow - previousWall
            ((processDelta.toDouble() / wallDelta.toDouble()) * 100.0 / cores.toDouble())
                .coerceIn(0.0, 100.0)
        } else {
            null
        }
        lastCpuWallMs = wallNow
        lastCpuProcessMs = processNow

        return mapOf(
            "deviceManufacturer" to Build.MANUFACTURER,
            "deviceModel" to Build.MODEL,
            "androidVersion" to Build.VERSION.RELEASE,
            "androidSdk" to Build.VERSION.SDK_INT,
            "batteryPercent" to battery,
            "batteryCharging" to batteryCharging,
            "batteryPowerSource" to powerSource,
            "batteryCurrentMa" to batteryCurrentMa,
            "batteryTemperatureC" to energy["temperatureC"],
            "screenBrightnessPercent" to brightnessPercent,
            "automaticBrightness" to automaticBrightness,
            "screenInteractive" to screenInteractive,
            "screenDimmedByBike" to (overrideBrightness != null),
            "appCpuPercent" to appCpuPercent,
            "processorCount" to cores,
            "memoryUsedBytes" to processMemory.totalPss.toLong() * 1024L,
            "memoryAvailableBytes" to resources.availableMemory,
            "memoryTotalBytes" to resources.totalMemory,
            "freeStorageBytes" to resources.availableStorage,
            "totalStorageBytes" to resources.totalStorage,
            "connectionType" to activeConnectionType(),
        )
    }

    private fun encodeMp4(outputPath: String, frames: List<Map<String, Any?>>, requestedFps: Int): Boolean {
        if (frames.size < 2) return false
        val width = ((frames.first()["width"] as Number).toInt() and 0xFFFFFFFE.toInt())
        val height = ((frames.first()["height"] as Number).toInt() and 0xFFFFFFFE.toInt())
        if (width < 2 || height < 2) return false
        val fps = requestedFps.coerceIn(1, 12)
        val mime = MediaFormat.MIMETYPE_VIDEO_AVC
        val codecInfo = MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.firstOrNull { info ->
            info.isEncoder && info.supportedTypes.any { it.equals(mime, ignoreCase = true) }
        } ?: return false
        val capabilities = codecInfo.getCapabilitiesForType(mime)
        val preferred = listOf(
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible,
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar,
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar,
        )
        val colorFormat = preferred.firstOrNull { capabilities.colorFormats.contains(it) } ?: return false
        val semiPlanar = colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar

        File(outputPath).parentFile?.mkdirs()
        File(outputPath).delete()
        val format = MediaFormat.createVideoFormat(mime, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat)
            setInteger(MediaFormat.KEY_BIT_RATE, max(500_000, width * height * fps * 2))
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        val codec = MediaCodec.createByCodecName(codecInfo.name)
        val muxer = MediaMuxer(outputPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var trackIndex = -1
        var muxerStarted = false
        val info = MediaCodec.BufferInfo()
        var completed = false
        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()
            frames.take(120).forEachIndexed { index, frame ->
                val rgb = frame["bytes"] as? ByteArray ?: return@forEachIndexed
                val inIndex = codec.dequeueInputBuffer(20_000)
                if (inIndex >= 0) {
                    val buffer = codec.getInputBuffer(inIndex) ?: return@forEachIndexed
                    buffer.clear()
                    val yuv = rgbToYuv420(rgb, width, height, semiPlanar)
                    if (buffer.remaining() >= yuv.size) buffer.put(yuv)
                    codec.queueInputBuffer(inIndex, 0, yuv.size, index * 1_000_000L / fps, 0)
                }
                while (true) {
                    val outIndex = codec.dequeueOutputBuffer(info, 0)
                    if (outIndex == MediaCodec.INFO_TRY_AGAIN_LATER) break
                    if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (!muxerStarted) {
                            trackIndex = muxer.addTrack(codec.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                        continue
                    }
                    if (outIndex >= 0) {
                        writeOutput(codec, muxer, trackIndex, muxerStarted, outIndex, info)
                    }
                }
            }
            val eosIndex = codec.dequeueInputBuffer(50_000)
            if (eosIndex >= 0) {
                codec.queueInputBuffer(eosIndex, 0, 0, frames.size * 1_000_000L / fps, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
            }
            var eos = false
            var attempts = 0
            while (!eos && attempts++ < 200) {
                val outIndex = codec.dequeueOutputBuffer(info, 20_000)
                when {
                    outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> if (!muxerStarted) {
                        trackIndex = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                    outIndex >= 0 -> {
                        eos = (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                        writeOutput(codec, muxer, trackIndex, muxerStarted, outIndex, info)
                    }
                }
            }
            completed = muxerStarted && eos
        } finally {
            try { codec.stop() } catch (_: Throwable) {}
            try { codec.release() } catch (_: Throwable) {}
            if (muxerStarted) try { muxer.stop() } catch (_: Throwable) {}
            try { muxer.release() } catch (_: Throwable) {}
        }
        val output = File(outputPath)
        return completed && output.exists() && output.length() > 1024
    }

    private fun writeOutput(codec: MediaCodec, muxer: MediaMuxer, trackIndex: Int, muxerStarted: Boolean, index: Int, info: MediaCodec.BufferInfo) {
        val buffer = codec.getOutputBuffer(index)
        if (buffer != null && info.size > 0 && muxerStarted && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
            buffer.position(info.offset)
            buffer.limit(info.offset + info.size)
            muxer.writeSampleData(trackIndex, buffer, info)
        }
        codec.releaseOutputBuffer(index, false)
    }

    private fun rgbToYuv420(rgb: ByteArray, width: Int, height: Int, semiPlanar: Boolean): ByteArray {
        val frameSize = width * height
        val output = ByteArray(frameSize + frameSize / 2)
        var yIndex = 0
        var uIndex = frameSize
        var vIndex = if (semiPlanar) frameSize + 1 else frameSize + frameSize / 4
        var rgbIndex = 0
        for (j in 0 until height) {
            for (i in 0 until width) {
                val r = rgb[rgbIndex].toInt() and 0xFF
                val g = rgb[rgbIndex + 1].toInt() and 0xFF
                val b = rgb[rgbIndex + 2].toInt() and 0xFF
                rgbIndex += 3
                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                output[yIndex++] = y.coerceIn(0, 255).toByte()
                if (j % 2 == 0 && i % 2 == 0) {
                    if (semiPlanar) {
                        output[uIndex] = u.coerceIn(0, 255).toByte()
                        output[vIndex] = v.coerceIn(0, 255).toByte()
                        uIndex += 2
                        vIndex += 2
                    } else {
                        output[uIndex++] = u.coerceIn(0, 255).toByte()
                        output[vIndex++] = v.coerceIn(0, 255).toByte()
                    }
                }
            }
        }
        return output
    }
}
