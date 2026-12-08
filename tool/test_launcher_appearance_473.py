"""Static UI routing and scope checks, not Android runtime tests."""
import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class Appearance473(unittest.TestCase):
    def test_routes(self):
        s=(L/'LauncherActivity.kt').read_text()
        for marker in ('"Ícones e aparência" to listOf(24, 27, 25, 20)', '"Widgets" to listOf(8, 11, 16)', 'Scope.ICONS, apps', '25 -> showAppNamesSettings()', 'Scope.DOCK'):
            self.assertIn(marker,s)
        self.assertNotIn('Aparência da tela inicial',s)
    def test_pack_preview(self):
        s=(L/'LauncherAppearanceDialog.kt').read_text()
        for marker in ('take(3)', 'loader.bind(image, app.component)', 'preview?.destroy()', 'editorClosed', 'current.copy(iconPack = selectedPack())'):
            self.assertIn(marker,s)
        self.assertNotIn('iconPack =',s.split('private fun dock(')[1].split('private fun icons(')[0])
    def test_names_reuse_and_search(self):
        s=(L/'LauncherAppNamesDialog.kt').read_text()
        for marker in ('ListView(ui.context)', 'convertView as? LinearLayout', 'LauncherDrawerPolicy.normalize', 'loader.destroy()', 'app.label', 'loader.bind'):
            self.assertIn(marker,s)
        self.assertNotIn('packageName',s)
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('renameApp(app)',a.split('private fun showAppNamesSettings()')[1].split('private fun renameApp(')[0])
    def test_compact_selector(self):
        s=(L/'LauncherSettingsUi.kt').read_text()
        for marker in ('screenWidthDp >= 360', 'LinearLayout.HORIZONTAL else LinearLayout.VERTICAL', 'minimumHeight = dp(48)'):
            self.assertIn(marker,s)
