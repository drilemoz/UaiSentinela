"""Static presentation contracts; no Android/Flutter runtime claims."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Dialogs476(unittest.TestCase):
    def test_old_dialogs_use_shared_context(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertNotIn('AlertDialog.Builder(this)', s)
        self.assertIn('.show().also(ui::style)', s)
        self.assertIn('dialog.show(); ui.style(dialog)', s)
        self.assertFalse(any('Toast.makeText' in line and 'ui::style' in line for line in s.splitlines()))
    def test_anchored_popup(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('contextPopup.show(design, root, anchor, compactActions, preview)', s)
        self.assertIn('PopupWindow(activity)', (L/'LauncherContextPopup.kt').read_text())
        menu=(L/'LauncherContextMenu.kt').read_text()
        self.assertIn('popup.showAsDropDown(anchor', menu)
        self.assertIn('close(); action.run()', menu)
    def test_diagnostics_and_folder(self):
        s=(L/'LauncherDiagnostics.kt').read_text()
        self.assertIn('it.show(); ui.style(it)', s)
        self.assertIn('setOnDismissListener', s)
        a=(L/'LauncherFolderDialogs.kt').read_text()
        self.assertIn('contentDescription = "Nome da pasta"', a)
        self.assertIn('input.error = "Nome inválido', a)
    def test_flutter_theme(self):
        s=(R/'lib/core/uaisentinela_design.dart').read_text()
        for t in ('dialogTheme: DialogThemeData(', 'actionsPadding:', 'popupMenuTheme: PopupMenuThemeData(', 'BorderRadius.circular(UaiSentinelaRadii.large)'):
            self.assertIn(t,s)
    def test_mirrors(self):
        for f in ['LauncherSettingsUi.kt','LauncherActivity.kt','LauncherDiagnostics.kt']:
            self.assertEqual((L/f).read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/f).read_bytes())
