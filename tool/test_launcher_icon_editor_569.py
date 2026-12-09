import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class IconEditor569(unittest.TestCase):
    def test_owns_document_state(self):
        a=(L/'LauncherActivity.kt').read_text(); e=(L/'LauncherIconEditor.kt').read_text()
        for token in ('iconEditor.restoreState(savedInstanceState)', 'iconEditor.saveState(outState)', 'if (iconEditor.onResult(requestCode, resultCode, data)) return', 'iconEditor.invalidate()'):
            self.assertIn(token,a)
        for token in ('private var pendingIconImage','private var iconEditGeneration','uri.scheme == "content"','iconOverrides.install(target, bytes)'):
            self.assertIn(token,e); self.assertNotIn(token,a)
    def test_stale_result_guards(self):
        e=(L/'LauncherIconEditor.kt').read_text()
        guard='!activity.isDestroyed && !activity.isFinishing && ticket == iconEditGeneration && backupRevision() == LauncherBackupStore.revision'
        self.assertEqual(e.count(guard),2)
        self.assertIn('fun invalidate() {\n        iconEditGeneration++\n        pendingIconImage = null',e)
    def test_catalog_names_and_order(self):
        a=(L/'LauncherActivity.kt').read_text(); c=(L/'LauncherAppCatalogLoader.kt').read_text()
        self.assertIn('LauncherAppCatalogLoader.display(apps, LauncherModuleTiles.entries(this), names::label)',a)
        self.assertIn('appsByComponent = displayed.associateBy { it.component }',a)
        self.assertIn('drawerController.replaceCatalog(displayed)',a)
        self.assertIn('(apps + modules).map { it.copy(label = label(it)) }',c)
        self.assertIn('collator.compare(a.label, b.label)',c)
