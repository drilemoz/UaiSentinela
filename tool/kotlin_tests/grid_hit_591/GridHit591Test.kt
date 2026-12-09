package alsistemas.uaisentinela.launcher
import android.content.ComponentName
import android.content.Context
import android.graphics.Rect
import android.widget.GridView

/** Runs actual hit resolver against deterministic Android API doubles, not an emulator. */
fun main() {
    val grid = GridView().apply { screenX = 16; screenY = 95; visible = Rect(0, 0, 400, 800); firstVisiblePosition = 20 }
    val apps = (20 until 52).associateWith { LauncherApp(ComponentName("app$it")) }.toMutableMap()
    for (pos in 20 until 52) {
        val i = pos - 20
        grid.children.add(LauncherGridTile(Context()).apply {
            boundPosition = pos; boundComponent = apps[pos]?.component
            screenX = 16 + (i % 4) * 100; screenY = 95 + (i / 4) * 100
            // Reproduce a clipped per-child rectangle at the first and last rows.
            if (i / 4 == 0 || i / 4 == 7) visible = Rect(0, 0, 0, 0)
        })
    }
    grid.nativeHit = { x, y -> if (x in 0 until 400 && y in 0 until 800) 20 + y / 100 * 4 + x / 100 else -1 }
    var checks = 0
    fun verify(ok: Boolean) { check(ok); checks++ }
    fun hit(x: Float, y: Float) = LauncherGridHit.find(grid, LauncherDropGeometry.fromScreen(x + 16, y + 95), apps::get)
    for (i in 0 until 32) for (dx in listOf(0f, 49f, 99f)) for (dy in listOf(0f, 49f, 99f)) {
        val x = (i % 4) * 100 + dx; val y = (i / 4) * 100 + dy
        verify(hit(x, y)?.first == apps[20 + i]); verify(hit(x, y)?.second === grid.children[i])
    }
    for ((x, y) in listOf(-1f to 0f, 400f to 1f, 0f to -1f, 0f to 800f)) verify(hit(x, y) == null)
    val first = grid.children.first() as LauncherGridTile
    first.boundFolderId = "folder"; first.boundComponent = null
    verify(hit(5f, 5f) == null)
    first.boundFolderId = null
    verify(hit(5f, 5f) == null)
    first.boundComponent = apps[20]?.component
    first.boundPosition = 21
    verify(hit(5f, 5f) == null)
    first.boundPosition = 20; first.boundComponent = apps[21]?.component
    verify(hit(5f, 5f) == null)
    first.boundComponent = apps[20]?.component
    verify(LauncherGridHit.boundAppAt(grid, first, 21, apps::get) == null)
    verify(LauncherGridHit.boundAppAt(grid, first, 20, apps::get) == apps[20])
    apps.remove(20); verify(hit(5f, 5f) == null)
    grid.nativeHit = { _, _ -> -1 }
    verify(hit(50f, 150f)?.first == apps[24])
    verify(hit(50f, 5f) == null)
    grid.isShown = false; verify(hit(50f, 150f) == null)
    // 598: after DOWN, pointToPosition can disagree or the native first-position
    // can move before UP. Keep the same bound component and original adapter slot.
    grid.isShown = true
    grid.firstVisiblePosition = 20
    apps[20] = LauncherApp(ComponentName("app20"))
    for (i in listOf(0, 3, 12, 28, 31)) {
        val pos = 20 + i
        val tile = grid.children[i] as LauncherGridTile
        val component = requireNotNull(apps[pos]).component
        grid.nativeHit = { _, _ -> pos }
        verify(hit((i % 4) * 100f + 50, (i / 4) * 100f + 50)?.second === tile)
        grid.nativeHit = { _, _ -> -1 }
        verify(LauncherGridHit.matchesPress(grid, tile, pos, component, apps::get))
        verify(LauncherGridHit.resolvePress(grid, pos, component, apps::get)?.second === tile)
        grid.firstVisiblePosition = 21
        verify(LauncherGridHit.boundApp(grid, tile, apps::get)?.component != component)
        verify(LauncherGridHit.matchesPress(grid, tile, pos, component, apps::get))
        verify(LauncherGridHit.resolvePress(grid, pos, component, apps::get)?.second === tile)
        grid.firstVisiblePosition = 20
        val replacement = LauncherGridTile(Context()).apply { boundPosition = pos; boundComponent = component }
        grid.children[i] = replacement
        verify(!LauncherGridHit.matchesPress(grid, tile, pos, component, apps::get))
        verify(LauncherGridHit.resolvePress(grid, pos, component, apps::get)?.second === replacement)
        replacement.boundComponent = ComponentName("different")
        verify(LauncherGridHit.resolvePress(grid, pos, component, apps::get) == null)
        replacement.boundComponent = component; replacement.boundFolderId = "folder"
        verify(LauncherGridHit.resolvePress(grid, pos, component, apps::get) == null)
        replacement.boundFolderId = null
        replacement.isShown = false
        verify(LauncherGridHit.resolvePress(grid, pos, component, apps::get) == null)
        replacement.isShown = true
        val originalApp = apps.remove(pos)
        verify(LauncherGridHit.resolvePress(grid, pos, component, apps::get) == null)
        apps[pos] = LauncherApp(ComponentName("different"))
        verify(LauncherGridHit.resolvePress(grid, pos, component, apps::get) == null)
        apps[pos] = requireNotNull(originalApp)
        grid.children.add(tile)
        verify(LauncherGridHit.resolvePress(grid, pos, component, apps::get) == null)
        grid.children.removeAt(grid.children.lastIndex)
        grid.children[i] = tile
    }
    checks += testPressRouter598()
    println("GridHit591/PressRouter598: $checks verificações aprovadas (dublês JVM)")
}
