package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.view.View

/** A deliberate hover over the center of a different icon groups instead of swapping. */
internal class LauncherWorkspaceFolderHover {
    data class Target(val position: Int, val component: ComponentName, val folderId: String?, val tile: View)
    private var target: Target? = null
    private var since = -1L

    fun update(next: Target?, now: Long) {
        val old = target
        if (old?.position == next?.position && old?.component == next?.component && old?.tile === next?.tile) return
        clear()
        target = next
        if (next != null) {
            since = now
            next.tile.alpha = 0.65f
        }
    }

    fun confirmed(next: Target?, now: Long): Target? {
        val old = target ?: return null
        return next?.takeIf { it.position == old.position && it.component == old.component &&
            it.folderId == old.folderId && it.tile === old.tile && LauncherWorkspaceFolderPolicy.armed(since, now) }
    }

    fun resetRecycled(tile: View) {
        if (target?.tile === tile) clear()
        tile.alpha = 1f
    }

    fun clear() {
        target?.tile?.alpha = 1f
        target = null
        since = -1L
    }
}
