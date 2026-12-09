import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Drawer479(unittest.TestCase):
    def test_shared_geometry(self):
        a=(L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherAppsAdapter.kt').read_text()
        for token in ('LauncherGridPolicy.drawerRows(rows, height, gap','count * plan.rows','drawerRowLayout = plan','plan?.padding','plan?.icon','plan?.lines','caption.includeFontPadding = plan == null','drawerRowLayout != plan'):
            self.assertIn(token,a)
    def test_auto_and_effective(self):
        a=(L/'LauncherAppearanceDialog.kt').read_text()
        self.assertIn('Automático (ajustar à tela)',a)
        self.assertIn('ui.status(drawerInfo)',a)
        self.assertIn('drawerRows = rows[drawerRows.selectedItemPosition]',a)
        self.assertIn('Grade atual:',(L/'LauncherActivity.kt').read_text())
    def test_legacy_action_lists(self):
        a='\n'.join((L/f).read_text() for f in ('LauncherActivity.kt','LauncherPageDialogs.kt','LauncherShortcutEditor.kt','LauncherIconEditor.kt'))
        self.assertNotIn('.setItems(',a)
        self.assertGreaterEqual(a.count('ui.choices('),8)
        self.assertIn('ui.choices("Escolher pacote de ícones"',a)
        self.assertIn('ui.choices("Posicionar na página',a)
        u=(L/'LauncherSettingsUi.kt').read_text()
        self.assertIn('dialog.dismiss(); onSelect(index)',u)
        self.assertIn('options.all { it.length <= 22 }',u)
    def test_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
