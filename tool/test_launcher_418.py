"""Visual layout integration contracts, not Android rendering tests."""
from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
L = ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'

class Launcher418(unittest.TestCase):
    def test_staged_style_and_persistence(self):
        a = (L/'LauncherAppearance.kt').read_text()
        d = (L/'LauncherAppearanceDialog.kt').read_text()
        for marker in ('val layoutStyle: String = "panel"', '.putString("layoutStyle", layoutStyle)', 'LauncherLayoutPolicy.normalize'):
            self.assertIn(marker, a)
        for marker in ('listOf("Painel", "Compacto")', 'styles[style.selectedItemPosition]', 'setNegativeButton("Cancelar", null)'):
            self.assertIn(marker, d)
    def test_bounded_upper_pane_and_grid(self):
        s = (L/'LauncherActivity.kt').read_text()
        s += (L/'LauncherWindowLayout.kt').read_text()
        for marker in ('LauncherLayoutPolicy.controlLimit(size, compact())', 'View.MeasureSpec.AT_MOST', 'View.MeasureSpec.UNSPECIFIED', 'addView(controls)', 'isVerticalScrollBarEnabled = true', 'workspace.addView(appSurface, LinearLayout.LayoutParams(-1, 0, 1f))', 'appSurface.addView(grid, android.widget.FrameLayout.LayoutParams(-1, -1))', 'resources.configuration.screenHeightDp'):
            self.assertIn(marker, s)
    def test_visual_feedback_and_accessibility(self):
        s = (L/'LauncherActivity.kt').read_text()
        for marker in ('design.backdrop()', 'design.interactive', 'minimumHeight = dp(48)', 'clock.contentDescription = "$timeText; abrir central de horário, clima e bateria"', 'installDrawerGesture(clock)'):
            self.assertIn(marker, s)
        self.assertIn('RippleDrawable', (L/'LauncherDesign.kt').read_text())
    def test_no_changes_to_android_manifest_or_permissions_by_new_policy(self):
        s = (L/'LauncherLayoutPolicy.kt').read_text()
        self.assertNotIn('import android', s)
    def test_history_and_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(), (ROOT/'tool/android/launcher_home'/p.name).read_bytes())
        self.assertEqual((ROOT/'lib/screens/app_info_history_panels.dart').read_text().count('_release418,\n  _release417,'),2)
