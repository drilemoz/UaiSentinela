import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Gestures531(unittest.TestCase):
    def setUp(self): self.s=(L/'LauncherActivity.kt').read_text()
    def test_origin_and_cancel(self):
        self.assertEqual(self.s.count('gridPressPoint = event.rawX to event.rawY'),1)
        self.assertIn('if (gridPressMoved) return',self.s)
        self.assertIn('event.rawX - point.first, event.rawY - point.second',self.s)
        self.assertIn('event.actionMasked != MotionEvent.ACTION_UP && event.actionMasked != MotionEvent.ACTION_CANCEL) gestureConsumed = true',self.s)
    def test_recycled_and_cancelled_visuals(self):
        for token in ('tile.isPressed = false','tile.isSelected = false','tile.isActivated = false','tile.jumpDrawablesToCurrentState()','grid.getChildAt(i).cancelLongPress()','grid.getChildAt(i).jumpDrawablesToCurrentState()','clearGridPressedState()'):
            self.assertIn(token,self.s)
    def test_idempotent_removal(self):
        self.assertIn('if (docked) dock.remove(app.component)',self.s)
        self.assertIn('A página mudou; abra novamente',self.s)
        dock=(L/'LauncherDock.kt').read_text().split('fun remove(component: ComponentName)')[1].split('fun toggle(')[0]
        self.assertIn('filterNot { it == component }',dock)
        self.assertNotIn('toggle(',dock)
    def test_mirrors(self):
        for n in ('LauncherActivity.kt','LauncherDock.kt'):
            self.assertEqual((L/n).read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/n).read_bytes())
