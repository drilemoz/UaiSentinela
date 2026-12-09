from pathlib import Path
import unittest
L = Path(__file__).resolve().parent / 'android/launcher_home'
class ClockLayout561(unittest.TestCase):
    def test_fixed_workspace(self):
        p=(L/'LauncherClockPolicy.kt').read_text()
        self.assertIn('val grid = Bounds(0, 0, w, h)',p)
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('!workspaceOverlayAt(point, includeEmpty = true)',a)
        self.assertIn('if (!saveClockPlacement(clockSurface.drop(event.x, event.y))) return false',a)
    def test_visible_collision_guard(self):
        p=(L/'LauncherClockPlacement.kt').read_text()
        self.assertIn('getLocalVisibleRect',p)
        self.assertIn('Rect.intersects(target, visible)',p)
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('adapter.cellComponents.getOrNull(slot) != null',a)
        self.assertIn('occupied + visibleWidgets',a)
    def test_editor_spacing_and_scroll(self):
        e=(L/'LauncherShortcutEditor.kt').read_text()
        self.assertEqual(e.count('gapDp = 8'),3)
        self.assertIn('ScrollView(ui.context).apply { addView(form) }',e)
        self.assertIn('bottomMargin = dp(gapDp)',(L/'LauncherSettingsUi.kt').read_text())
    def test_renderer_separated(self):
        a=(L/'LauncherActivity.kt').read_text(); r=(L/'LauncherClockRenderer.kt').read_text()
        self.assertIn('clockRenderer.build(this, design',a)
        self.assertIn('clockRenderer.render(desktopClock',a)
        self.assertNotIn('private var appliedClockStyle',a)
        self.assertIn('fun build(',r)
        self.assertIn('appliedClockStyle = null',r)
