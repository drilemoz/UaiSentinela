import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TEMPLATE = ROOT / 'tool/android/launcher_home/LauncherActivity.kt'
ACTIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherActivity.kt'

class Build34Regression(unittest.TestCase):
    def test_click_uses_activity_adapter_not_grid_adapter(self):
        source = TEMPLATE.read_text()
        self.assertIn('chooseCellApp(this@LauncherActivity.adapter.logicalPosition(position))', source)
        self.assertNotIn('chooseCellApp(adapter.logicalPosition(position))', source)
    def test_bottom_alignment_uses_java_setter(self):
        source = TEMPLATE.read_text()
        self.assertIn('grid.setStackFromBottom(appearance.desktop && !drawer)', source)
        self.assertNotIn('grid.stackFromBottom', source)
        self.assertIn('grid.setSelection(if (appearance.desktop && !drawer)', source)
    def test_native_mirror(self):
        self.assertEqual(TEMPLATE.read_bytes(), ACTIVE.read_bytes())
