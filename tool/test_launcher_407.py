"""Static launcher contracts; Android UI behavior requires a device."""
import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
NATIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher407(unittest.TestCase):
    def test_dock_persistence_independent_and_bounded(self):
        dock = (NATIVE/'LauncherDock.kt').read_text()
        for marker in ('Context.MODE_PRIVATE', 'getString("dock"', 'putString("dock"', '.distinct().take(MAX_DOCK)', 'MAX_DOCK = 4', 'values.remove(component)', 'values.add(component)', 'fun clear() = save(emptyList())'):
            self.assertIn(marker, dock)
        self.assertNotIn('putString("favorites"', dock)
    def test_reordering_bounds(self):
        for filename in ('LauncherDock.kt','LauncherFavorites.kt'):
            source = (NATIVE/filename).read_text()
            self.assertIn('if (index < 0 || target !in values.indices) return false', source)
            self.assertIn('values.add(target, values.removeAt(index))', source)
    def test_dock_and_gestures_are_separate_from_scroll(self):
        activity = (NATIVE/'LauncherActivity.kt').read_text() + (NATIVE/'LauncherSurfaceGestures.kt').read_text()
        for marker in ('workspace.addView(appSurface, LinearLayout.LayoutParams(-1, 0, 1f))', 'appSurface.addView(grid, android.widget.FrameLayout.LayoutParams(-1, -1))', 'workspace.addView(dockPanel', 'dockPanel.visibility = if (drawer || !appearance.showDock) View.GONE else View.VISIBLE', 'installDrawerGesture(clock)', 'installDrawerGesture(this)', 'target.performClick()', 'MotionEvent.ACTION_CANCEL', 'HomeDirection.UP -> if (!drawer())', 'HomeDirection.DOWN -> if (drawer())', 'target.parent?.requestDisallowInterceptTouchEvent(false)', 'dock.move(app.component, -1)', 'favorites.move(app.component, 1)', 'dock.clear(); filterApps()'):
            self.assertIn(marker, activity)
        self.assertNotIn('installDrawerGesture(grid)', activity)
