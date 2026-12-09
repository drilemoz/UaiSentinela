package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.os.Handler
import android.view.View
import android.widget.PopupWindow
import alsistemas.uaisentinela.AppDiagnostics

/** Owns contextual popup lifetime and catalog publication deferred by a visible menu. */
internal class LauncherContextPopup(private val activity: Activity, private val handler: Handler) {
    var appActionsPopup: PopupWindow? = null
        private set
    private var heldAppMenu: PopupWindow? = null
    private var catalogAfterPopup: (() -> Unit)? = null

    fun deferCatalog(publish: () -> Unit): Boolean {
        if (appActionsPopup == null) return false
        catalogAfterPopup = publish
        return true
    }

    fun dismissPreview() {
        val preview = heldAppMenu
        heldAppMenu = null
        preview?.dismiss()
    }

    fun close() {
        catalogAfterPopup = null
        appActionsPopup?.dismiss()
        appActionsPopup = null
        heldAppMenu = null
    }

    fun show(design: LauncherDesign, root: View, anchor: View?, compactActions: List<LauncherContextMenu.Action>, preview: Boolean) {
        appActionsPopup?.dismiss()
        fun releasePopup() {
            val publish = catalogAfterPopup
            catalogAfterPopup = null
            if (publish != null) handler.post { publish() }
        }
        val menu = LauncherContextMenu(activity, design)
        val popup = PopupWindow(activity)
        appActionsPopup = popup
        if (preview) heldAppMenu = popup
        popup.setOnDismissListener {
            if (heldAppMenu === popup) heldAppMenu = null
            if (appActionsPopup === popup) { appActionsPopup = null; releasePopup() }
        }
        if (runCatching { menu.show(popup, root, anchor, compactActions, preview) }
                .onFailure { AppDiagnostics.launcherFailure("appActionsPopup", it) }.isSuccess) return
        if (heldAppMenu === popup) heldAppMenu = null
        appActionsPopup = null
        releasePopup()
        if (!preview) menu.showDialog(compactActions)
    }
}
