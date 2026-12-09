import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]; L=R/'tool/android/launcher_home'
class Consolidation545(unittest.TestCase):
    def test_screen_hit_geometry_is_shared(self):
        a=(L/'LauncherActivity.kt').read_text(); g=(L/'LauncherDropGeometry.kt').read_text()
        self.assertNotIn('getGlobalVisibleRect',a)
        self.assertGreaterEqual(a.count('LauncherDropGeometry.fromScreen'),6)
        self.assertIn('getLocalVisibleRect',g); self.assertIn('getLocationOnScreen',g)
        self.assertIn('LauncherDropGeometry.fromRoot',a)
    def test_pressed_state(self):
        a=(L/'LauncherActivity.kt').read_text(); s=(L/'LauncherPressedState.kt').read_text()
        for token in ('LauncherPressedState.clear(grid)','LauncherPressedState.clear(dockRow)'): self.assertIn(token,a)
        for token in ('view.isPressed = false','view.cancelLongPress()','view.jumpDrawablesToCurrentState()','reset(group.getChildAt(i))'): self.assertIn(token,s)
        self.assertNotIn('isSelected =',s)
    def test_preferences_readback(self):
        f=(L/'LauncherFavorites.kt').read_text(); d=(L/'LauncherDock.kt').read_text()
        self.assertIn('saveSlots(next)\n        return slots() == next',f)
        self.assertIn('saveSlots(updated)\n        return slots() == updated',f)
        self.assertIn('save(next)\n        return components() == next',d)
    def test_invalid_release_cannot_open_menu(self):
        s=(L/'LauncherWorkspaceInteraction.kt').read_text()
        self.assertLess(s.index('release && moved -> Press.CANCEL'),s.index('release -> Press.MENU'))
        self.assertIn('!slop.isFinite()',s)
    def test_mirror(self):
        for f in L.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/f.name).read_bytes())
