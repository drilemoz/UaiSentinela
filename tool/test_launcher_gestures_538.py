import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R/'tool/android/launcher_home'
A = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Gestures538(unittest.TestCase):
    def setUp(self): self.s=(L/'LauncherActivity.kt').read_text()
    def test_single_owner(self):
        self.assertIn('if (iconGesture.ownsStream) return@setOnItemLongClickListener true',self.s)
        self.assertIn('if (!iconGesture.ownsStream) activateGridApp',self.s)
        self.assertIn('iconGesture.begin(PendingAppPress',self.s)
        self.assertIn('iconGesture.markHeld()',self.s)
    def test_release_identity(self):
        self.assertIn('refreshAppPress(candidate, event.rawX, event.rawY)',(L/'LauncherPhysicalPressRouter.kt').read_text())
        self.assertIn('if (owned && ::grid.isInitialized) cancelGridTouch()',self.s)
        self.assertIn('activateGridApp(resolved.app, resolved.tile)',self.s)
    def test_overlays_and_accessibility(self):
        self.assertIn('LauncherTouchTargets.overlay(point, desktopClock, desktopEmpty.takeIf { includeEmpty }',self.s)
        h=(L/'LauncherTouchTargets.kt').read_text()
        for token in ['point.hits(clock) || (empty != null && point.hits(empty))','point.hits(widgets.getChildAt(it))']:
            self.assertIn(token,h)
        for token in ['SCROLL_STATE_FLING','isTouchExplorationEnabled != true','iconGesture.wasInterrupted']:
            self.assertIn(token,self.s + (L/'LauncherPhysicalPressRouter.kt').read_text())
    def test_open_gate_and_recovery(self):
        self.assertIn('externalLaunchGate.reset()',self.s)
        launch=self.s.split('private fun launchExternalApp')[1].split('private fun launchSafely')[0]
        self.assertIn('finally {',launch)
        self.assertIn('loadApps(force = true)',launch)
        self.assertEqual(launch.count('LauncherApps.start(this, app)'),1)
    def test_mirrors(self):
        for name in ['LauncherActivity.kt','LauncherIconGesture.kt','LauncherLaunchGate.kt','LauncherInteractionTrace.kt']:
            self.assertEqual((L/name).read_bytes(),(A/name).read_bytes())
