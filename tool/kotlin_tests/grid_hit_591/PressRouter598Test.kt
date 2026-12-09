package alsistemas.uaisentinela.launcher
import android.content.Context
import android.content.ComponentName
import android.view.MotionEvent
import android.view.View
import android.widget.GridView
import alsistemas.uaisentinela.launcher.LauncherInteractionHistory.Event

/** Real router and anchor resolver with deterministic Android doubles. */
internal fun testPressRouter598(): Int {
    val grid = GridView()
    val component = ComponentName("original")
    val app = LauncherApp(component)
    val other = LauncherApp(ComponentName("other"))
    val apps = mutableMapOf(0 to app, 1 to other)
    fun tile(pos: Int, item: LauncherApp) = LauncherGridTile(Context()).apply {
        boundPosition = pos; boundComponent = item.component
    }
    grid.children.add(tile(0, app)); grid.children.add(tile(1, other))
    data class Anchor(val position: Int, val component: ComponentName, val tile: View)
    val gesture = LauncherIconGesture<Anchor>()
    var taps = 0; var holds = 0; var resolves = 0; var checks = 0
    val events = mutableListOf<Event>()
    val router = LauncherPhysicalPressRouter(Context(), gesture, {}, { anchor, _, _ ->
        resolves++
        LauncherGridHit.resolvePress(grid, anchor.position, anchor.component, apps::get)?.let { anchor.copy(tile=it.second) }
    }, { events.add(it) }, { gesture.clear() }, {
        check(it.component == component); taps++
    }, { check(it.component == component); holds++ })
    fun verify(ok: Boolean) { check(ok); checks++ }
    fun begin() { taps=0; holds=0; resolves=0; events.clear(); gesture.begin(Anchor(0,component,grid.children[0]),50f,50f,100L) }
    fun route(action: Int, x: Float=50f, time: Long=146L) = router.route(MotionEvent(action,x,50f,time),false)
    begin(); grid.nativeHit={_,_->1}; grid.firstVisiblePosition=1
    verify(route(MotionEvent.ACTION_UP)); verify(taps==1 && holds==0 && resolves==1)
    begin(); grid.children[0]=tile(0,app)
    verify(!route(MotionEvent.ACTION_UP,time=502)); verify(taps==0 && holds==1)
    begin(); verify(!route(MotionEvent.ACTION_UP,x=90f)); verify(taps==0 && holds==0 && resolves==0)
    begin(); route(MotionEvent.ACTION_MOVE,x=90f); route(MotionEvent.ACTION_UP); verify(taps==0 && holds==0)
    begin(); route(MotionEvent.ACTION_POINTER_DOWN); verify(route(MotionEvent.ACTION_UP)); verify(taps==0 && Event.TAP_REJECTED_INTERRUPTED in events)
    begin(); apps[0]=other; verify(route(MotionEvent.ACTION_UP)); verify(taps==0 && Event.TAP_REJECTED_TARGET in events)
    apps[0]=app; begin(); grid.children[0]=tile(0,other); verify(route(MotionEvent.ACTION_UP)); verify(taps==0)
    grid.children[0]=tile(0,app); begin(); route(MotionEvent.ACTION_CANCEL); verify(!gesture.ownsStream && taps==0)
    return checks
}
