package alsistemas.uaisentinela.launcher

/** Pure policy shared by the long-press router and explicit cell selector. */
internal object LauncherWorkspaceInteraction {
    enum class Press { WAIT, MENU, DRAG, CANCEL }
    const val MENU_GRACE_MS = 180L
    fun pressDecision(valid: Boolean, move: Boolean, release: Boolean, cancelled: Boolean,
                      dx: Float, dy: Float, slop: Float): Press {
        if (!valid || cancelled || !dx.isFinite() || !dy.isFinite() || !slop.isFinite()) return Press.CANCEL
        val moved = kotlin.math.hypot(dx, dy) > slop.coerceAtLeast(1f)
        return when {
            move && moved -> Press.DRAG
            release && moved -> Press.CANCEL // No drag can start after the pointer is released.
            release -> Press.MENU // A recognized long press is not a normal tap.
            else -> Press.WAIT
        }
    }

    data class Target(val slot: Int, val rowFromBottom: Int, val column: Int)
    /** The HOME stores rows from the bottom; use logical slots, never adapter padding. */
    fun <T : Any> targets(slots: List<T?>, app: T, columns: Int): List<Target> {
        val c = columns.coerceAtLeast(1)
        val alreadyPlaced = app in slots
        return slots.indices.filter { slots[it] != app && (alreadyPlaced || slots[it] == null) }
            .map { Target(it, it / c + 1, it % c + 1) }
    }

    fun canUninstall(target: String, own: String, system: Boolean): Boolean =
        target.isNotBlank() && target != own && !system
}
