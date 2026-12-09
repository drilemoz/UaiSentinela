package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout

/** Creates the HOME search bar; navigation stays with the owning Activity. */
internal object LauncherHomeSearchBar {
    fun build(activity: Activity, design: LauncherDesign, wallpaperVisible: Boolean, visible: Boolean,
              button: (String, () -> Unit) -> Button, onSearch: () -> Unit, onStore: () -> Unit): LinearLayout {
        fun dp(value: Int) = LauncherDesign.dp(activity, value)
        return LinearLayout(activity).apply {
            gravity = Gravity.CENTER_VERTICAL
            val surfaceColor = if (wallpaperVisible) (design.surface and 0x00FFFFFF) or 0xD9000000.toInt() else design.raised
            background = design.shape(activity, surfaceColor, radius = 26, outlined = false)
            val searchControl = button("Pesquisar aplicativos") {
                onSearch()
            }.apply {
                gravity = Gravity.CENTER_VERTICAL or Gravity.START
                setTextColor(design.muted)
                textSize = 14f
                setSingleLine(true)
                ellipsize = android.text.TextUtils.TruncateAt.END
                background = design.interactive(activity, Color.TRANSPARENT, radius = 26, outlined = false)
                stateListAnimator = null
                elevation = 0f
                setPaddingRelative(dp(16), 0, dp(6), 0)
                val magnifier = HomeSearchGlyph(false, design.muted).apply { setBounds(0, 0, dp(22), dp(22)) }
                setCompoundDrawablesRelative(magnifier, null, null, null)
                compoundDrawablePadding = dp(10)
                contentDescription = "Pesquisar aplicativos"
            }
            addView(searchControl, LinearLayout.LayoutParams(0, dp(48), 1f))
            addView(View(activity).apply { setBackgroundColor(design.border) }, LinearLayout.LayoutParams(dp(1), dp(24)))
            addView(android.widget.ImageButton(activity).apply {
                background = design.interactive(activity, Color.TRANSPARENT, radius = 24, outlined = false)
                stateListAnimator = null
                elevation = 0f
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(12), dp(12), dp(12), dp(12))
                setImageDrawable(runCatching { activity.packageManager.getApplicationIcon("com.android.vending") }.getOrNull()
                    ?: HomeSearchGlyph(true, design.primary))
                contentDescription = "Abrir Google Play Store"
                tooltipText = "Google Play Store"
                setOnClickListener { onStore() }
            }, LinearLayout.LayoutParams(dp(48), dp(48)))
            visibility = if (visible) View.VISIBLE else View.GONE
        }
    }
}
