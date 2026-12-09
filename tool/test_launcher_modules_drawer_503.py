"""Regression contracts for the virtual module entries."""
import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
L = ROOT / 'tool/android/launcher_home'
A = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'

class ModulesDrawer503(unittest.TestCase):
    def test_catalog_is_shared(self):
        apps = (L/'LauncherApps.kt').read_text()
        activity = (L/'LauncherActivity.kt').read_text()
        self.assertIn('LauncherModuleCatalog.entries.map { entry ->', apps)
        self.assertIn('LauncherModuleCatalog.shortcutClass(context.packageName, entry)', apps)
        self.assertIn('entry.label, entry)', apps)
        self.assertIn('appsByComponent = displayed.associateBy', activity)
        self.assertIn('LauncherAppCatalogLoader.display(apps, LauncherModuleTiles.entries(this), names::label)' , activity)
        self.assertNotIn('LauncherModuleTiles', apps.split('internal object LauncherApps {')[1])
    def test_dispatch_and_long_press(self):
        activity = (L/'LauncherActivity.kt').read_text()
        apps = (L/'LauncherApps.kt').read_text()
        self.assertIn('app.module?.let { openCatalogEntry(it, origin); return }', activity)
        self.assertIn('if (drawer && appearance.desktop', activity)
        self.assertIn('actions.add("Informações do módulo" to { showModuleActions(module) })', activity)
        self.assertIn('require(app.module == null)', apps)
        menu = activity.split('private fun showModuleActions')[1].split('private fun showAppActions')[0]
        self.assertIn('openCatalogEntry(entry)', menu)
        self.assertNotIn('favorites.', menu)
        self.assertNotIn('dock.', menu)
    def test_search_and_local_icons(self):
        apps = (L/'LauncherApps.kt').read_text()
        activity = (L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherAppsAdapter.kt').read_text()
        self.assertIn('Sentinela ${it.id} ${it.label} ${it.description} ${it.group.label}', apps)
        self.assertIn('LauncherModuleTiles::searchTerms', activity)
        self.assertIn('icons.bind(image, app.component, renderedIcon)', activity)
        self.assertIn('useLocalModuleIcon', (L/'LauncherIcons.kt').read_text())
        self.assertEqual(apps.count('-> R.drawable.ic_module_'), 17)
    def test_bootstrap_mirrors(self):
        for name in ('LauncherApps.kt','LauncherActivity.kt'):
            self.assertEqual((A/name).read_bytes(), (L/name).read_bytes())
