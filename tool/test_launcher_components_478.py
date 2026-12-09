"""Static contracts; Android and Flutter runtime are not exercised here."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R/'tool/android/launcher_home'
A = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class SharedComponents478(unittest.TestCase):
    def test_actions_and_help_are_shared(self):
        ui = (L/'LauncherSettingsUi.kt').read_text()
        for token in ('PRIMARY, SECONDARY, TERTIARY', 'fun helpButton(', 'fun helpRow(', 'fun status(', 'fun radio(', 'state_enabled'):
            self.assertIn(token, ui)
        self.assertIn('LauncherHeaderIcons.Kind.HELP', (L/'LauncherSettingsMenu.kt').read_text())
        self.assertIn('ui.radio(option.label, index + 1)', (L/'LauncherGestureSettings.kt').read_text())
        self.assertIn('ActionStyle.PRIMARY', (L/'LauncherActivity.kt').read_text())
    def test_field_reuse(self):
        ui = (L/'LauncherSettingsUi.kt').read_text()
        self.assertIn('= textField(prompt).apply', ui)
        for file, token in [('LauncherAppNamesDialog.kt','ui.searchField("Buscar aplicativo")'), ('LauncherExternalWidget.kt','ui.searchField("Buscar widget")'), ('LauncherActivity.kt','searchField("Buscar aplicativos")'), ('LauncherFolderDialogs.kt','ui.textField("Nome da pasta")'), ('LauncherShortcutEditor.kt','ui.textField("Nome do atalho")')]:
            self.assertIn(token, (L/file).read_text())
    def test_adaptive_selector(self):
        ui = (L/'LauncherSettingsUi.kt').read_text()
        for token in ('fontScale <= 1.15f', 'Spinner.MODE_DROPDOWN', 'getDropDownView', 'setPopupBackgroundDrawable', 'setSingleLine(false)', 'trackTintList'):
            self.assertIn(token,ui)
    def test_flutter_reuse(self):
        shared = (R/'lib/widgets/uaisentinela_settings_ui.dart').read_text()
        settings = (R/'lib/screens/settings_screen.dart').read_text()
        appearance = (R/'lib/screens/appearance_settings_screen.dart').read_text()
        for t in ('UaiSentinelaSettingsSection', 'UaiSentinelaSettingsTile'):
            self.assertIn('class '+t, shared)
            self.assertIn(t+'(', settings)
        for t in ('UaiSentinelaSettingsTile(', 'UaiSentinelaSectionHeading(', 'Axis.vertical', 'MediaQuery.textScalerOf', 'HelpButton('):
            self.assertIn(t, appearance)
        self.assertNotIn('class _SettingsTile', settings)
        self.assertIn('scrollable: true', (R/'lib/widgets/help_button.dart').read_text())
    def test_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(), (A/p.name).read_bytes())
