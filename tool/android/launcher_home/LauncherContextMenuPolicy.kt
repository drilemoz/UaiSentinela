package alsistemas.uaisentinela.launcher

/** Coordinates relative to the anchor; all inputs use the same screen coordinate system. */
internal object LauncherContextMenuPolicy {
    data class Placement(val width: Int, val height: Int, val xOffset: Int, val yOffset: Int)
    fun place(left: Int, top: Int, right: Int, bottom: Int, anchorLeft: Int, anchorTop: Int,
              anchorWidth: Int, anchorHeight: Int, desiredWidth: Int, desiredHeight: Int, gap: Int): Placement {
        val width = desiredWidth.coerceIn(1, (right - left).coerceAtLeast(1))
        val above = (anchorTop - top - gap).coerceAtLeast(0)
        val below = (bottom - anchorTop - anchorHeight - gap).coerceAtLeast(0)
        val useAbove = above >= desiredHeight || (below < desiredHeight && above > below)
        val height = desiredHeight.coerceIn(1, (if (useAbove) above else below).coerceAtLeast(1))
        val x = (anchorLeft + (anchorWidth - width) / 2).coerceIn(left, (right - width).coerceAtLeast(left))
        return Placement(width, height, x - anchorLeft, if (useAbove) -anchorHeight - height - gap else gap)
    }
}
