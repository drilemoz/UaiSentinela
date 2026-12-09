package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.ColorDrawable
import android.view.DragEvent
import android.view.View
import android.widget.LinearLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

/** Owns the window shell, insets and bounded controls, not launcher interaction state. */
internal object LauncherWindowLayout {
    data class Views(val root: LinearLayout, val controls: LinearLayout, val landscape: Boolean)
    fun build(activity: Activity, design: () -> LauncherDesign, appearance: () -> LauncherAppearance,
              drawer: () -> Boolean, compact: () -> Boolean, onDrop: (DragEvent) -> Boolean): Views {
        fun dp(value: Int) = LauncherDesign.dp(activity, value)
        fun vertical() = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        // Transparent surface, not a copied wallpaper bitmap. Opaque root in the drawer/panel.
        activity.window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        activity.window.setFormat(PixelFormat.TRANSLUCENT)
        WindowCompat.setDecorFitsSystemWindows(activity.window, false)
        WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
            isAppearanceLightStatusBars = !design().dark
            isAppearanceLightNavigationBars = !design().dark
        }
        val root = vertical().apply {
            background = design().backdrop()
            isFocusableInTouchMode = true
            setOnDragListener { _, event -> onDrop(event) }
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            val horizontal = dp(LauncherLayoutPolicy.horizontalMargin(appearance().desktop, drawer(), compact(), appearance().homeHorizontalMargin))
            val vertical = dp(LauncherLayoutPolicy.verticalMargin(appearance().desktop, drawer(), compact(), appearance().homeVerticalMargin))
            view.setPadding(horizontal + bars.left, vertical + bars.top, horizontal + bars.right, vertical + maxOf(bars.bottom, keyboard.bottom))
            insets
        }
        activity.setContentView(root)
        ViewCompat.requestApplyInsets(root)
        root.requestFocus()
        val controls = vertical()
        val landscape = !appearance().desktop && activity.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        if (landscape) {
            root.orientation = LinearLayout.HORIZONTAL
            val scroll = android.widget.ScrollView(activity).apply { addView(controls) }
            root.addView(scroll, LinearLayout.LayoutParams(0, -1, 1f).apply { marginEnd = dp(16) })
        } else {
            // Measure against actual available height, including IME and multi-window insets.
            val scroll = object : android.widget.ScrollView(activity) {
                override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                    val mode = View.MeasureSpec.getMode(heightMeasureSpec)
                    val size = View.MeasureSpec.getSize(heightMeasureSpec)
                    val bounded = if (mode == View.MeasureSpec.UNSPECIFIED || size <= 0) heightMeasureSpec
                        else View.MeasureSpec.makeMeasureSpec(LauncherLayoutPolicy.controlLimit(size, compact()), View.MeasureSpec.AT_MOST)
                    super.onMeasure(widthMeasureSpec, bounded)
                }
            }.apply {
                isFillViewport = false
                isVerticalScrollBarEnabled = true
                addView(controls)
            }
            root.addView(scroll, LinearLayout.LayoutParams(-1, -2))
        }
        return Views(root, controls, landscape)
    }
}
