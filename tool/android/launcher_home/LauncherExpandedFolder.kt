package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.Dialog
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout

/** Shared folder presentation: full window or bounded popup, without search. */
internal object LauncherExpandedFolder {
    fun header(ui: LauncherSettingsUi, root: LinearLayout, title: String, manage: (() -> Unit)?, close: () -> Unit) {
        val bar = LinearLayout(ui.context).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(ui.label(title, 21f).apply {
                setTypeface(null, Typeface.BOLD); maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(0, -2, 1f))
            if (manage != null) addView(LauncherHeaderIcons.button(ui.context, ui.design, LauncherHeaderIcons.Kind.SETTINGS, "Preferências da pasta", manage), LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
            addView(LauncherHeaderIcons.button(ui.context, ui.design, LauncherHeaderIcons.Kind.CLOSE, "Fechar pasta", close), LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
        }
        ui.append(root, bar, LauncherDesign.CARD_GAP_DP)
    }

    fun dialog(activity: Activity, root: View, design: LauncherDesign, full: Boolean = true): Dialog = Dialog(activity,
        if (full) { if (design.dark) android.R.style.Theme_Material_NoActionBar else android.R.style.Theme_Material_Light_NoActionBar }
        else { if (design.dark) android.R.style.Theme_Material_Dialog_NoActionBar else android.R.style.Theme_Material_Light_Dialog_NoActionBar }).apply {
        setContentView(root, ViewGroup.LayoutParams(-1, if (full) -1 else -2))
        setCancelable(true)
        setCanceledOnTouchOutside(false)
    }

    fun popup(dialog: Dialog, activity: Activity, design: LauncherDesign, opacity: Int) {
        dialog.window?.apply {
            setBackgroundDrawable(design.shape(activity, LauncherOpacityPolicy.folderColor(design.surface, opacity), LauncherDesign.POPUP_RADIUS_DP, true))
            setLayout((activity.resources.displayMetrics.widthPixels * .94f).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    @Suppress("DEPRECATION")
    fun expand(dialog: Dialog, design: LauncherDesign) {
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(design.surface))
            clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND or WindowManager.LayoutParams.FLAG_FULLSCREEN)
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            statusBarColor = design.surface; navigationBarColor = design.surface
            decorView.systemUiVisibility = if (design.dark) 0 else View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
    }
}
