import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class SwipeRouter573(unittest.TestCase):
    def test_router_owns_state_and_delegation(self):
        a=(L/'LauncherActivity.kt').read_text(); s=(L/'LauncherSwipeRouter.kt').read_text()
        self.assertIn('swipeRouter.route(event, drawer, organizing, localDrag != null)?.let { return it }',a)
        for token in ('var gestureConsumed = false','var verticalLoopEdge = 0','touchController.swipe.directionFor','LauncherGridPolicy.verticalLoopTarget'):
            self.assertNotIn(token,a); self.assertIn(token,s)
        self.assertIn('get() = swipeRouter.gestureConsumed',a)
        self.assertIn('get() = swipeRouter.verticalLoopEdge',a)
    def test_cancel_native_before_action_and_recycle(self):
        s=(L/'LauncherSwipeRouter.kt').read_text()
        self.assertEqual(s.count('try { dispatchNative(cancel) } finally { cancel.recycle() }'),2)
        self.assertLess(s.rindex('dispatchNative(cancel)'),s.index('performAction(action)'))
        self.assertIn('clearAppPress()',s)
        self.assertIn('return dispatchNative(event)',s)
        self.assertIn('return null',s)
    def test_no_eager_grid_access(self):
        a=(L/'LauncherActivity.kt').read_text(); s=(L/'LauncherSwipeRouter.kt').read_text()
        self.assertIn('::dp, { grid }, { adapter.count }, ::horizontalDrawer',a)
        self.assertLess(s.index('if (direction != null)'),s.index('grid().canScrollVertically'))
        self.assertIn('if (gestureConsumed)',s)
