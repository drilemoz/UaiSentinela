"""Contracts for shared module labels and icon overrides, without synthetic activity lookups."""
import unittest
from pathlib import Path
L=Path(__file__).resolve().parents[1]/'tool/android/launcher_home'
class ModuleCustomization506(unittest.TestCase):
    def test_names_shared_and_search_preserves_original(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('LauncherAppCatalogLoader.display(apps, LauncherModuleTiles.entries(this), names::label)',a)
        self.assertIn('(apps + modules).map { it.copy(label = label(it)) }',(L/'LauncherAppCatalogLoader.kt').read_text())
        self.assertIn('if (!available(app.component)) return',(L/'LauncherShortcutEditor.kt').read_text())
        self.assertIn('{ it in appsByComponent }',a)
        self.assertIn('names.set(component, value)',a)
        self.assertIn('refreshAppNames(); filterApps()',a)
        self.assertIn('${it.id} ${it.label} ${it.description}',(L/'LauncherApps.kt').read_text())
    def test_shared_actions_no_uninstall_for_modules(self):
        a=(L/'LauncherActivity.kt').read_text()
        menu=a.split('private fun showAppActions')[1].split('val ui = LauncherSettingsUi')[0]
        for marker in ['Renomear atalho','Personalizar ícone']:
            self.assertLess(menu.index(marker),menu.index('val module = app.module'))
        self.assertIn('} else {\n            actions.add("Informações do aplicativo"',menu)
        self.assertIn('LauncherModuleTiles.resolve(activity.packageName, target) != null ||',(L/'LauncherIconEditor.kt').read_text())
    def test_all_surfaces_and_fallback(self):
        a=(L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherAppsAdapter.kt').read_text() + '\n' + (L/'LauncherDockRenderer.kt').read_text(); i=(L/'LauncherIcons.kt').read_text()
        self.assertIn('icons.bind(image, app.component, renderedIcon)',a)
        self.assertIn('icons.bind(view as ImageView, app.component, side)',a)
        self.assertIn('icons.bind(image, component, dp(19))',a)
        self.assertIn('LauncherModuleTiles.resolve(appContext.packageName, target)?.let',i)
        self.assertIn('pack?.drawable(component, side) ?: original(component)',i)
        self.assertIn('useLocalModuleIcon(individual, overrides.get(component), iconPack)',i)
        self.assertIn('if (module != null) view.setImageResource(LauncherModuleTiles.icon(module))',i)
