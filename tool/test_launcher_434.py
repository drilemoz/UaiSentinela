"""Static UI integration contracts; actual sizing and gestures need Android."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher434(unittest.TestCase):
    def setUp(self):
        self.s=(L/'LauncherActivity.kt').read_text()
        self.d=self.s.split('private fun renderDock()')[1].split('private fun chooseDockApp()')[0]
    def test_center_independent_of_stored_shortcuts(self):
        self.assertIn('LauncherDockLayout.slots(stored)',self.d)
        self.assertIn('index == LauncherDockLayout.CENTER',self.d)
        self.assertIn('tag = DOCK_DRAWER_TAG',self.d)
        self.assertIn('LinearLayout.LayoutParams(0, -2, 1f)',self.d)
        self.assertNotIn('dockPanel.visibility',self.d)
        self.assertIn('const val MAX_DOCK = 4',(L/'LauncherDock.kt').read_text())
    def test_drawer_access(self):
        self.assertIn('setOnClickListener { showDrawer(true) }',self.d)
        self.assertIn('installDrawerGesture(this)',self.d)
        self.assertIn('gestureHandle.visibility = if (!drawer && !appearance.showDock) View.VISIBLE else View.GONE',self.s)
    def test_transparency_migration(self):
        a=(L/'LauncherAppearance.kt').read_text()
        for marker in ['val dockBackground: Boolean = false','!prefs.contains("dock_transparency_v434")','putBoolean("dockBackground", false)','putBoolean("dock_transparency_v434", true)','putBoolean("dockBackground", dockBackground)']:
            self.assertIn(marker,a)
        self.assertIn('if (!appearance.dockBackground) null',self.s)
    def test_drop_and_missing_shortcuts(self):
        self.assertIn('if (slot?.tag == DOCK_DRAWER_TAG) return false',self.s)
        self.assertIn('key == null && canAdd && !addShown',self.d)
        self.assertIn('dock.place(drag.component, anchor)',self.s)
        self.assertIn('icons.bind(view as ImageView, app.component, side)',self.d)
        self.assertIn('ImageView.ScaleType.FIT_CENTER',self.d)
    def test_mirror_and_history(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release434,\n  _release433,'),2)
