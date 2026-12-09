package alsistemas.uaisentinela.launcher

import android.widget.GridView

/** Applies grid transitions only. No navigation or delayed state commits. */
internal object LauncherGridMotion {
    fun reset(grid: GridView) {
        grid.animate().cancel()
        grid.alpha = 1f
        grid.translationY = 0f
        grid.translationX = 0f
        grid.scaleX = 1f
        grid.scaleY = 1f
    }
    fun drawer(grid: GridView, alpha: Float, offset: Float, scale: Float, durationMs: Long) {
        grid.alpha = alpha
        grid.translationY = offset
        grid.scaleX = scale
        grid.scaleY = scale
        grid.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .setDuration(durationMs).start()
    }
    fun page(grid: GridView, alpha: Float, offset: Float, scale: Float, durationMs: Long) {
        grid.alpha = alpha
        grid.translationX = offset
        grid.scaleX = scale; grid.scaleY = scale
        grid.animate().alpha(1f).translationX(0f).scaleX(1f).scaleY(1f)
            .setInterpolator(android.view.animation.DecelerateInterpolator()).setDuration(durationMs).start()
    }
}
