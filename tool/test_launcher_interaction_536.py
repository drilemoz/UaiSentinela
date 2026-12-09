import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
L = ROOT / 'tool/android/launcher_home'
A = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'

class Interaction536(unittest.TestCase):
    def test_mirrors(self):
        for name in ('LauncherInteractionTrace.kt','LauncherActivity.kt','LauncherDiagnostics.kt','LauncherApps.kt'):
            self.assertEqual((L/name).read_bytes(), (A/name).read_bytes())

    def test_observer_is_separate(self):
        s = (L/'LauncherActivity.kt').read_text()
        controller = (L/'LauncherTouchController.kt').read_text()
        observer = controller.split('fun observeInteraction(')[1].split('fun dispatch(')[0]
        for marker in ('ACTION_DOWN','ACTION_UP','ACTION_CANCEL','DOWN_APP','DOWN_OTHER'):
            self.assertIn(marker, observer)
        for marker in ('super.dispatchTouchEvent','showDrawer(','launchApp(','postDelayed','ACTION_CANCEL,'):
            self.assertNotIn(marker, observer)
        self.assertIn('return touchController.dispatch(event, ::routeTouchEvent, ::finishPhysicalTouch)', s)
        self.assertIn('try { route(event) } finally', controller)

    def test_launch_and_click_distinguished(self):
        s = (L/'LauncherActivity.kt').read_text()
        for marker in ('GRID_CLICK_APP','GRID_CLICK_EMPTY','DOCK_CLICK','FOLDER_CLICK','OPEN_REQUEST','OPEN_INACTIVE','OPEN_DUPLICATE','OPEN_DISPATCHED','OPEN_FAILED','PRESS_DRAG','PRESS_MENU','SWIPE'):
            self.assertIn('Event.FOLDER_CLICK', (L/'LauncherFolderDialogs.kt').read_text()) if marker == 'FOLDER_CLICK' else self.assertIn('TraceEvent.'+marker, s + (L/'LauncherSwipeRouter.kt').read_text())
        a = (L/'LauncherApps.kt').read_text()
        self.assertIn('Event.OPEN_SERVICE',a)
        self.assertIn('Event.OPEN_DIRECT',a)

    def test_export_and_privacy(self):
        d = (L/'LauncherDiagnostics.kt').read_text()
        self.assertIn('val interactions = LauncherInteractionTrace.snapshot()',d)
        self.assertIn('header + interactions + format',d)
        trace = (L/'LauncherInteractionTrace.kt').read_text()
        for marker in ('capacity: Int = 80','entries.removeFirst()','@Synchronized','UP não garante clique'):
            self.assertIn(marker,trace)
        for marker in ('ComponentName','SharedPreferences','Log.','rawX','rawY'):
            self.assertNotIn(marker,trace)
