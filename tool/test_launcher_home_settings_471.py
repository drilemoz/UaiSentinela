"""Static contracts for scoped editors, not Android execution."""
import re
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class HomeSettings471(unittest.TestCase):
    def test_scope_ownership(self):
        dialog=(L/'LauncherAppearanceDialog.kt').read_text()
        reset=(L/'LauncherAppearanceScope.kt').read_text()
        model=(L/'LauncherAppearance.kt').read_text().split('fun save')[0]
        fields=set(re.findall(r'val (\w+):',model))-{'theme'}
        owned = {}
        for name in ('home', 'drawer', 'dock', 'icons'):
            body=dialog.split(f'private fun {name}(')[1].split('private fun ')[0].split('return { current.copy(')[1]
            owned[name]=set(re.findall(r'\b(\w+) = ',body))
        self.assertEqual(set.union(*owned.values()),fields)
        self.assertEqual(sum(map(len,owned.values())),len(fields))
        for name, expected in owned.items():
            body=reset.split(f'Scope.{name.upper()} -> current.copy(')[1].split('Scope.')[0]
            self.assertEqual(expected,set(re.findall(r'\b(\w+) = defaults\.',body)))
    def test_editor_staging_and_dependencies(self):
        s=(L/'LauncherAppearanceDialog.kt').read_text()
        for text in ('onSave(read())','setNegativeButton("Cancelar", null)','LauncherAppearanceScope.restore(current, scope)','onSave(LauncherAppearance())','homeLabel.isEnabled = checked','shade.isEnabled = desktop.isChecked && wallpaper.isChecked','battery.isEnabled = !desktop.isChecked'):
            self.assertIn(text,s)
        self.assertNotIn('.save(',s)
        self.assertNotIn('style.isEnabled',s)
    def test_routes_and_pages(self):
        s=(L/'LauncherActivity.kt').read_text() + (L/'LauncherPageDialogs.kt').read_text()
        for text in ('"Tela inicial" to listOf(0, 30, 12, 13, 7, 15)','"Dock" to listOf(22, 17, 4)','LauncherAppearanceScope.Scope.HOME','LauncherAppearanceScope.Scope.DOCK','ui.switch(form, "Rolagem circular", favorites.loopPages())','favorites.setLoopPages(checked); renderPages()','dialog.dismiss(); managePage(index)'):
            self.assertIn(text,s)
        page=(L/'LauncherPageDialogs.kt').read_text().split('fun managePages() {')[1].split('private fun managePage(')[0]
        self.assertNotIn('it.packageName',page)
        self.assertIn('LauncherPagePolicy.MAX_PAGES',page)
    def test_shared_components(self):
        s=(L/'LauncherSettingsUi.kt').read_text()
        for text in ('fun selector(', 'fun switch(', 'minimumHeight = dp(48)', 'design.raised','thumbTintList','contentDescription = title'):
            self.assertIn(text,s)
    def test_mirrors(self):
        for p in L.glob('*.kt'): self.assertEqual(p.read_bytes(),(A/p.name).read_bytes())
