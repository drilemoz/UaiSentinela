import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher430(unittest.TestCase):
    def test_gesture_guards(self):
        s=(L/'LauncherActivity.kt').read_text().split('override fun dispatchTouchEvent')[1].split('private fun installDrawerGesture')[0]
        s += (L/'LauncherSwipeRouter.kt').read_text()
        for x in ('(horizontalDrawer() || (appearance.desktop && !drawer) || verticalLoopEdge != 0)', '!organizing && localDrag == null','isTouchExplorationEnabled != true','LauncherDropGeometry.fromScreen','ACTION_CANCEL','getLongPressTimeout','grid.canScrollVertically','super.dispatchTouchEvent(cancel)'):
            self.assertIn(x,s)
    def test_settings(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('18 -> LauncherGestureSettings.show(this, appearance.desktop)',s)
        self.assertIn('"Gestos e comportamento" to listOf(18)',s)
    def test_mirror(self):
        for f in L.glob('*.kt'): self.assertEqual(f.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/f.name).read_bytes())
