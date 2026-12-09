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

/** Full-window drawer folder presentation; shared picker retains search, icons and callbacks. */
internal object LauncherExpandedFolder {
    fun header(ui: LauncherSettingsUi, root: LinearLayout, title: String, manage: (() -> Unit)?, close: () -> Unit) {
        val bar = LinearLayout(ui.context).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(ui.label(title, 26f).apply {
                setTypeface(null, Typeface.BOLD); maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(0, -2, 1f))
            if (manage != null) addView(ui.button("Organizar", style = LauncherSettingsUi.ActionStyle.TERTIARY, action = manage))
            addView(ui.button("×", "Fechar pasta", LauncherSettingsUi.ActionStyle.TERTIARY, close).apply {
                textSize = 24f
            }, LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
        }
        ui.append(root, bar, 16)
    }

    fun dialog(activity: Activity, root: View): Dialog = Dialog(activity, android.R.style.Theme_Material_Light_NoActionBar).apply {
        setContentView(root, ViewGroup.LayoutParams(-1, -1))
        setCancelable(true)
        setCanceledOnTouchOutside(false)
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
