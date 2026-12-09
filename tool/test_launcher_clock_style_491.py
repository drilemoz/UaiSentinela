"""Static contracts; does not run Android views."""
from pathlib import Path
import unittest
L = Path(__file__).resolve().parents[1]/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class ClockStyle491(unittest.TestCase):
    def test_style_independent(self):
        n=(L/'LauncherNames.kt').read_text()
        self.assertIn('fun clockStyle()',n)
        self.assertNotIn('clock_x',n.split('fun setClockStyle')[1].split('fun setClockVisible')[0])
        self.assertIn('LauncherClockStylePolicy.valid(key, value)',(L/'LauncherBackupPolicy.kt').read_text())
    def test_editor_staged_and_native_clock(self):
        a=(L/'LauncherActivity.kt').read_text()
        e=a.split('private fun showClockStyleEditor()')[1].split('private fun showClockEditor()')[0]
        self.assertEqual(e.count('names.setClockStyle'),1)
        self.assertIn('setPositiveButton("Salvar") { _, _ -> names.setClockStyle(draft())',e)
        self.assertIn('setNegativeButton("Cancelar", null)',e)
        self.assertIn('preview.configureStyle(draft())',e)
        self.assertIn('time.format24Hour = LauncherClockStylePolicy.timePattern',(L/'LauncherClockRenderer.kt').read_text())
    def test_preview_and_surface_geometry(self):
        p=(L/'LauncherClockPreview.kt').read_text()
        s=(L/'LauncherClockSurface.kt').read_text()
        self.assertIn('requestedHeightDp(config, style.date != "hidden")',p)
        self.assertIn('requestedHeightDp(config, showDate)',s)
        self.assertIn('requestedHeightDp(next, dateVisible)',s)
        self.assertIn('if (!editable) return false',p)
