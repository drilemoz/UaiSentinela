package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout

/** Miniature uses the same bounded asynchronous icon cache as the workspace. */
internal object LauncherWorkspaceFolderPreview {
    fun clear(frame: FrameLayout, icons: LauncherIcons) {
        val old = frame.getChildAt(1) as? LinearLayout ?: return
        for (r in 0 until old.childCount) {
            val row = old.getChildAt(r) as LinearLayout
            for (c in 0 until row.childCount) icons.unbind(row.getChildAt(c) as ImageView)
        }
        frame.removeView(old)
    }

    fun show(frame: FrameLayout, folder: LauncherFolder, size: Int, design: LauncherDesign,
             icons: LauncherIcons, apps: Map<ComponentName, LauncherApp>) {
        clear(frame, icons)
        val context = frame.context
        val mini = (size / 3).coerceAtLeast(1)
        val gap = (size / 24).coerceAtLeast(1)
        val keys = LauncherFolderPolicy.preview(folder.members)
        val preview = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = design.shape(context, design.raised, 12, false)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        repeat(2) { r ->
            val row = LinearLayout(context).apply { gravity = Gravity.CENTER }
            repeat(2) { c ->
                val key = keys.getOrNull(r * 2 + c)
                val image = ImageView(context)
                val component = key?.let(ComponentName::unflattenFromString)
                if (component != null && component in apps) icons.bind(image, component, mini)
                else if (key != null) image.setImageResource(android.R.drawable.sym_def_app_icon)
                row.addView(image, LinearLayout.LayoutParams(mini, mini).apply { setMargins(gap, gap, gap, gap) })
            }
            preview.addView(row)
        }
        frame.addView(preview, FrameLayout.LayoutParams(-1, -1))
    }
}
