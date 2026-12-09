import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class PhysicalPress575(unittest.TestCase):
    def test_physical_router_owns_classification(self):
        a=(L/'LauncherActivity.kt').read_text(); r=(L/'LauncherPhysicalPressRouter.kt').read_text()
        self.assertIn('physicalPress.route(event, !drawer)',a)
        self.assertNotIn('iconGesture.release(',a)
        self.assertIn('iconGesture.release(',r)
        self.assertLess(r.index('clearPress()'),r.index('onTap(resolved)'))
        self.assertIn('iconGesture.interrupt(); cancelHold()',r)
    def test_terminal_cleanup_even_on_early_returns(self):
        a=(L/'LauncherActivity.kt').read_text(); t=(L/'LauncherTouchController.kt').read_text()
        self.assertIn('touchController.dispatch(event, ::routeTouchEvent, ::finishPhysicalTouch)',a)
        cleanup=a.split('private fun finishPhysicalTouch()')[1].split('private fun routeTouchEvent')[0]
        for token in ('finishAppPressStream()', 'gestureStart = null','gestureConsumed = false','verticalLoopEdge = 0','clockEditTouch = false'):
            self.assertIn(token,cleanup)
        state=a.split('private fun finishAppPressStream()')[1].split('private fun queueAppPress')[0]
        for token in ('handler.removeCallbacks(fallbackHold)','handler.removeCallbacks(appPressMenu)','iconGesture.clear()','gridPressPoint = null','gridPressMoved = false','pendingAppPress = null','contextPopup.dismissPreview()'):
            self.assertIn(token,state)
        self.assertIn('try { route(event) } finally',t)
        self.assertIn('MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL',t)
    def test_all_swipe_consumption_paths_clear_press(self):
        r=(L/'LauncherSwipeRouter.kt').read_text()
        self.assertEqual(r.count('clearAppPress()'),2)
        self.assertNotIn('if (!drawer) clearAppPress()',r)
        for section in (r.split('if (target != null)')[1].split('return true')[0],r.split('if (!scroll && action != HomeAction.NONE)')[1].split('return true')[0]):
            self.assertLess(section.index('clearAppPress()'),section.index('dispatchNative(cancel)'))
    def test_rejected_press_not_marked_held(self):
        a=(L/'LauncherActivity.kt').read_text().split('private fun queueAppPress')[1].split('private fun activateGridApp')[0]
        self.assertLess(a.index('if (gridPressMoved) return'),a.index('iconGesture.markHeld()'))
