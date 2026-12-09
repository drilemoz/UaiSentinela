import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class GestureBuildfix495(unittest.TestCase):
    def test_widget_edge_receiver(self):
        s=(L/'LauncherWidgetGridEditor.kt').read_text()
        for name in ('resizeRightEdge','resizeTopEdge'):
            self.assertIn('private var '+name+' = false',s)
            self.assertGreaterEqual(s.count('this@LauncherWidgetGridEditor.'+name),2)
        self.assertNotIn('private var right =',s)
        self.assertNotIn('private var top =',s)
    def test_swipe_and_release(self):
        s=(L/'LauncherActivity.kt').read_text().split('override fun dispatchTouchEvent')[1].split('private fun installDrawerGesture')[0]
        s += (L/'LauncherSwipeRouter.kt').read_text()
        for marker in ('touchController.swipe.directionFor', 'event.actionMasked == MotionEvent.ACTION_MOVE || event.actionMasked == MotionEvent.ACTION_UP', 'event.actionMasked != MotionEvent.ACTION_UP && event.actionMasked != MotionEvent.ACTION_CANCEL) gestureConsumed = true'):
            self.assertIn(marker,s)
        swipe=(L/'LauncherSwipeTracker.kt').read_text()
        for marker in ('LauncherGesturePolicy.swipeThreshold(normalPx, fastPx, slop, elapsed)', 'if (released) start = null', 'elapsed >= timeout'):
            self.assertIn(marker,swipe)
    def test_dock_and_drag(self):
        s=(L/'LauncherActivity.kt').read_text()
        d=(L/'LauncherSurfaceGestures.kt').read_text().split('fun installDrawerGesture')[1]
        self.assertIn('moved = moved || LauncherGesturePolicy.movedBeyondSlop',d)
        self.assertIn('!moved && !LauncherGesturePolicy.movedBeyondSlop',d)
        for marker in ('launcherFailure(if (area == Area.DRAWER) "drawerDrag" else "workspaceDrag", it)', 'launcherFailure("organizationDrag", it)'):
            self.assertIn(marker,s)
