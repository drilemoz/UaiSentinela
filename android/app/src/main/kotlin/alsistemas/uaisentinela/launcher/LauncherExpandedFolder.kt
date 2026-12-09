package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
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
        ui.append(root, bar, 16)
    }

    fun dialog(activity: Activity, root: View, full: Boolean = true): Dialog = Dialog(activity, if (full) android.R.style.Theme_Material_Light_NoActionBar else android.R.style.Theme_Material_Light_Dialog_NoActionBar).apply {
        setContentView(root, ViewGroup.LayoutParams(-1, if (full) -1 else -2))
        setCancelable(true)
        setCanceledOnTouchOutside(false)
    }

    fun popup(dialog: Dialog, activity: Activity) {
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.WHITE))
            setLayout((activity.resources.displayMetrics.widthPixels * .92f).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    @Suppress("DEPRECATION")
    fun expand(dialog: Dialog) {
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.WHITE))
            clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND or WindowManager.LayoutParams.FLAG_FULLSCREEN)
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            statusBarColor = Color.WHITE; navigationBarColor = Color.WHITE
            decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
    }
}
