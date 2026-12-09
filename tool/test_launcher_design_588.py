"""Static integration contracts for the 587–588 migration; no runtime claims."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Design588(unittest.TestCase):
    def test_update_single_action_and_versions(self):
        s=(R/'lib/screens/github_updates_screen.dart').read_text()
        self.assertEqual(s.count('_updates.check()'),1)
        self.assertIn('UaiSentinelaModuleHeader',s)
        self.assertIn('_updates.history.first',s)
        self.assertIn('Última conhecida',s)
        self.assertIn('Nenhuma release encontrada',s)
        self.assertEqual(s.count('horizontal: UaiSentinelaSpacing.md, vertical: 4'),3)
    def test_history_notes_and_install(self):
        s=(R/'lib/services/github_release_update_service.dart').read_text()
        self.assertIn('Full Changelog|Changelog completo',s)
        self.assertIn('notesForReading',s)
        self.assertIn('Consultar alterações no GitHub.',s)
        u=(R/'lib/screens/github_updates_screen.dart').read_text()
        self.assertIn('openRelease(item.tag)',u)
        self.assertIn('confirmed == true',u)
        self.assertIn('_updates.install()',u)
    def test_settings_header_is_outside_scroller(self):
        for name in ['LauncherSettingsMenu.kt','LauncherAppearanceDialog.kt']:
            s=(L/name).read_text()
            self.assertIn('root.addView(header)',s)
            self.assertIn('root.addView(scroll, LinearLayout.LayoutParams(-1, -2, 1f))',s)
            self.assertIn('.setView(root)',s)
            self.assertIn('LauncherDesign.SCREEN_MARGIN_DP',s)
            self.assertIn('close.setOnClickListener { dialog.dismiss() }',s)
    def test_flutter_migrations(self):
        for name in ['settings_screen.dart','appearance_settings_screen.dart']:
            s=(R/'lib/screens'/name).read_text()
            self.assertIn('appBar: const UaiSentinelaModuleHeader',s)
