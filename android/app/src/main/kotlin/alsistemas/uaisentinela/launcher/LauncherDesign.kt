package alsistemas.uaisentinela.launcher

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.util.TypedValue
import org.json.JSONObject
import java.io.File

/** Tokens portados de lib/core/uaisentinela_design.dart; sem engine Flutter. */
internal data class LauncherDesign(val dark: Boolean) {
    val background = if (dark) 0xFF06111E.toInt() else 0xFFF3F7FB.toInt()
    val surface = if (dark) 0xFF0C1A29.toInt() else Color.WHITE
    val raised = if (dark) 0xFF102338.toInt() else 0xFFEAF1F8.toInt()
    val primary = if (dark) 0xFF16B8FF.toInt() else 0xFF006FA8.toInt()
    val text = if (dark) 0xFFF0F5FA.toInt() else 0xFF182A3A.toInt()
    val muted = if (dark) 0xFFB4C5D5.toInt() else 0xFF485D70.toInt()
    val border = if (dark) 0xFF304357.toInt() else 0xFFD2DFEA.toInt()
    val green = if (dark) 0xFF38D982.toInt() else 0xFF176B40.toInt()

    fun shape(context: Context, color: Int = surface, radius: Int = 18, outlined: Boolean = true) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(context, radius).toFloat()
            if (outlined) setStroke(dp(context, 1), border)
        }

    fun interactive(context: Context, color: Int = raised, radius: Int = 14, outlined: Boolean = true) =
        RippleDrawable(ColorStateList.valueOf((primary and 0x00FFFFFF) or 0x26000000),
            shape(context, color, radius, outlined), shape(context, Color.WHITE, radius, false))

    fun backdrop() = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(raised, background, background))

    companion object {
        fun read(context: Context, appearance: LauncherAppearance = LauncherAppearance.read(context)): LauncherDesign {
            val systemDark = context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
            val mode = runCatching {
                JSONObject(File(context.filesDir, "appearance_settings.json").readText()).optString("theme")
            }.getOrDefault("system")
            val effectiveMode = if (appearance.theme == "inherit") mode else appearance.theme
            return LauncherDesign(when (effectiveMode) { "dark" -> true; "light" -> false; else -> systemDark })
        }
        fun dp(context: Context, value: Int): Int = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), context.resources.displayMetrics
        ).toInt()
    }
}
