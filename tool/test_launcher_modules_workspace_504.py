"""Workspace module shortcuts reuse native persistence and allowlisted destinations."""
import unittest
from pathlib import Path
L = Path(__file__).resolve().parents[1] / 'tool/android/launcher_home'
class ModuleWorkspace504(unittest.TestCase):
    def test_shared_catalog_and_pickers(self):
        a = (L/'LauncherActivity.kt').read_text()
        self.assertIn('appsByComponent = displayed.associateBy', a)
        self.assertIn('drawerController.replaceCatalog(displayed)', a)
        self.assertIn('LauncherDrawerPolicy.index(displayed,', (L/'LauncherDrawerController.kt').read_text())
        self.assertEqual((a + (L/'LauncherFolderDialogs.kt').read_text()).count('val candidates = appsByComponent.values.filter'), 5)
        self.assertIn('icons.prewarm(apps.map { it.component })', a)
    def test_same_drag_path(self):
        a = (L/'LauncherActivity.kt').read_text()
        self.assertIn('if (drawer && appearance.desktop', a)
        self.assertIn('if (press.drawer) beginDrawerDrag(tile, it)', a)
        self.assertIn('Area.DRAWER -> appsByComponent.keys', a)
        self.assertIn('folders.add(folderId, drag.component)', a)
        self.assertIn('dock.place(drag.component, anchor)', a)
        self.assertIn('favorites.placeAt(drag.component, workspaceDropPosition', a)
    def test_actions_and_dispatch(self):
        a = (L/'LauncherActivity.kt').read_text()
        menu = a.split('private fun showAppActions')[1].split('private fun showDrawerSettings')[0]
        for marker in ('Abrir módulo', 'Fixar no início', 'Adicionar ao dock', 'Adicionar à pasta', 'Posicionar na grade', 'Informações do módulo'):
            self.assertIn(marker, menu)
        self.assertLess(menu.index('Renomear atalho'), menu.index('val module = app.module'))
        self.assertIn('app.module?.let { openCatalogEntry(it, origin); return }', a)
    def test_icon_before_android_lookup(self):
        i = (L/'LauncherIcons.kt').read_text().split('fun bind(')[1].split('private fun loadBitmap')[0]
        self.assertIn('LauncherModuleTiles.resolve(appContext.packageName, component)', i)
        self.assertLess(i.index('LauncherModuleTiles.resolve'), i.index('executor.execute'))
        self.assertIn('unbind(view)\n            view.setImageResource', i)
    def test_module_identity_allowlist(self):
        s=(L/'LauncherModuleRequest.kt').read_text()
        self.assertIn('if (componentPackage != packageName) return null', s)
        self.assertIn('return find(className.removePrefix(prefix))', s)
