package android.widget
import android.content.Context
import android.view.View
open class LinearLayout(@Suppress("UNUSED_PARAMETER") context: Context): View()
class GridView : View() {
    var firstVisiblePosition = 0
    val children = mutableListOf<View>()
    val childCount get() = children.size
    var nativeHit: (Int, Int) -> Int = { _, _ -> -1 }
    fun indexOfChild(view: View) = children.indexOf(view)
    fun getChildAt(index: Int): View = children[index]
    fun pointToPosition(x: Int, y: Int) = nativeHit(x, y)
}
