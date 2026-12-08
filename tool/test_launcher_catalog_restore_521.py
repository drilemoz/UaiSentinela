import unittest
from pathlib import Path
L=Path(__file__).resolve().parents[1]/'tool/android/launcher_home'
class CatalogRestore521(unittest.TestCase):
    def test_pack_matching_and_epoch(self):
        pack=(L/'LauncherIconPack.kt').read_text()
        self.assertIn('mapping[component.flattenToString()]?.let { return it }',pack)
        self.assertIn('if (LauncherModuleTiles.resolve(ownPackage, component) != null) return null',pack)
        self.assertIn('return packageMapping[component.packageName]',pack)
        self.assertIn('LauncherCatalogRestorePolicy.packageFallback(mapping)',pack)
        self.assertIn('if (mapping.isEmpty()) runCatching',pack)
        icons=(L/'LauncherIcons.kt').read_text()
        self.assertIn('fun invalidatePack() { packRevision.incrementAndGet(); clear() }',icons)
        self.assertIn('val drawable = custom ?: ',icons)
    def test_unfiltered_anchor(self):
        s=(L/'LauncherActivity.kt').read_text()
        for x in ('if (!drawer || searchExpanded || drawerRestorePending || !loaded || !rememberDrawer()) return', 'if (!open) saveDrawerPosition()', 'if (open && drawer && !searchExpanded) saveDrawerPosition()', 'drawerRestorePending = !searchExpanded', 'restoreDrawerPosition()', 'drawerPage = index / drawerPageSize.coerceAtLeast(1)', 'else grid.setSelection(index)', 'if (drawerRestorePending && drawer && !searchExpanded) drawerGeometryDirty = true'):
            self.assertIn(x,s)
    def test_reset_is_local_and_confirmed(self):
        s=(L/'LauncherActivity.kt').read_text().split('private fun restoreLauncherDefaults()')[1].split('private fun showLauncherSettings()')[0]
        self.assertIn('.setPositiveButton("Restaurar")',s)
        self.assertIn('LauncherBackupPolicy.sections + setOf("launcher_drawer_position", "launcher_home_extras")',s)
        self.assertIn('if (!externalWidget.restoreDefaults())',s)
        self.assertIn('recreate()',s)
        self.assertNotIn('deleteRecursively',s)
        w=(L/'LauncherExternalWidget.kt').read_text().split('fun restoreDefaults()')[1].split('private fun stopIfEmpty()')[0]
        self.assertLess(w.index('save(Policy.Collection())'),w.index('forEach(::delete)'))
    def test_counts_are_not_ui_blocking(self):
        s=(L/'LauncherAppearanceDialog.kt').read_text()
        self.assertIn('reportWorker.submit',s)
        self.assertIn('reportWorker.shutdownNow()',s)
        self.assertIn('Personalizações individuais têm prioridade',s)
