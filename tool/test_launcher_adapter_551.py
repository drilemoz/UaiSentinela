"""Refactoring contracts: a single owner for grid data and binding."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R / 'tool/android/launcher_home'

class Adapter551(unittest.TestCase):
    def setUp(self):
        self.activity = (L / 'LauncherActivity.kt').read_text()
        self.adapter = (L / 'LauncherAppsAdapter.kt').read_text()

    def test_no_activity_navigation_in_adapter(self):
        self.assertNotIn('inner class AppsAdapter', self.activity)
        self.assertNotIn('override fun getView(', self.activity)
        for token in ('LauncherActivity', 'launchApp(', 'startActivity(', 'getSharedPreferences('):
            self.assertNotIn(token, self.adapter)
        self.assertIn('adapter = LauncherAppsAdapter(this, icons, workspaceFolderHover,', self.activity)
        self.assertIn('::wallpaperLabel', self.activity)

    def test_submission_publishes_complete_data_once(self):
        for method, fields in [('submitDrawer', ('drawerResults = results', 'items = page')), ('submitWorkspace', ('this.items = items', 'cellComponents = components', 'cells = components.map', 'cellFolders = components.map'))]:
            body = self.adapter.split('fun ' + method)[1].split('\n    }')[0]
            self.assertEqual(body.count('notifyDataSetChanged()'), 1)
            for field in fields:
                self.assertLess(body.index(field), body.index('notifyDataSetChanged()'))
            self.assertIn('adapter.' + method + '(', self.activity)
        self.assertEqual(self.adapter.count('private set'), 5)
        for field in ('items', 'drawerResults', 'cells', 'cellComponents', 'cellFolders'):
            self.assertNotIn('adapter.' + field + ' =', self.activity)

    def test_recycled_identity_and_icon_order(self):
        body = self.adapter.split('override fun getView(')[1]
        for token in ('workspaceFolderHover.resetRecycled(tile)', 'tile.boundComponent = app?.component', 'tile.boundFolderId = folder?.id', 'LauncherWorkspaceFolderPreview.clear(frame, icons)'):
            self.assertLess(body.index(token), body.index('if (folder != null)'))
        self.assertIn('icons.unbind(image)', body)
        self.assertIn('icons.bind(image, app.component, renderedIcon)', body)
        self.assertIn('grid.indexOfChild(tile) != position - grid.firstVisiblePosition', self.adapter)

    def test_source_mirror_and_bootstrap(self):
        for name in ('LauncherAppsAdapter.kt', 'LauncherActivity.kt'):
            self.assertEqual((L / name).read_bytes(), (R / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher' / name).read_bytes())
        self.assertIn('cp "$ROOT/tool/android/launcher_home/"*.kt', (R / 'tool/bootstrap_android.sh').read_text())
