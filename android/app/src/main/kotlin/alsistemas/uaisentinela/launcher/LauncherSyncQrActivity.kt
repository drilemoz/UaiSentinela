package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

/** Isolated scanner; never pairs or sends data. */
class LauncherSyncQrActivity : FlutterActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        super.onCreate(savedInstanceState)
    }

    override fun getDartEntrypointFunctionName() = "alSyncQrMain"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "uaisentinela/al_sync_qr")
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "cancel" -> { result.success(null); setResult(Activity.RESULT_CANCELED); finish() }
                    "scanned" -> {
                        val raw = call.arguments as? String
                        val code = raw?.let(LauncherSyncPolicy::invitationFromQr)
                        if (code == null) result.error("invalid_qr", "Convite inválido", null)
                        else {
                            result.success(null)
                            setResult(Activity.RESULT_OK, Intent().putExtra(EXTRA_CODE, code))
                            finish()
                        }
                    }
                    else -> result.notImplemented()
                }
            }
    }

    companion object {
        const val REQUEST = 7461
        const val EXTRA_CODE = "al_sync_invitation"
    }
}
