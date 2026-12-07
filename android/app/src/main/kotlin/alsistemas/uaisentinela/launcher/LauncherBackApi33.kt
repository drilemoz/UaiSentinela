package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import androidx.annotation.RequiresApi

@RequiresApi(33)
internal object LauncherBackApi33 {
    fun register(activity: Activity, action: () -> Unit): () -> Unit {
        val callback = OnBackInvokedCallback { action() }
        val dispatcher = activity.onBackInvokedDispatcher
        dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback)
        return { dispatcher.unregisterOnBackInvokedCallback(callback) }
    }
}
