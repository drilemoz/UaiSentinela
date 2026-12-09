package alsistemas.uaisentinela.launcher

import android.view.View
import android.view.ViewGroup

/** Clear transient touch highlights without changing logical selection or saved positions. */
internal object LauncherPressedState {
    private fun reset(view: View) {
        view.isPressed = false
        view.cancelLongPress()
        view.jumpDrawablesToCurrentState()
    }

    fun clear(group: ViewGroup) {
        reset(group)
        for (i in 0 until group.childCount) reset(group.getChildAt(i))
    }
}
