"""Contratos estáticos da gaveta 425; testes no Android continuam necessários."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Drawer425(unittest.TestCase):
    def test_single_search_header(self):
        s=(L/'LauncherActivity.kt').read_text()
        for marker in ('heading.visibility = if (appearance.desktop || drawer) View.GONE', 'searchRow.visibility = if (drawer && searchExpanded) View.VISIBLE else View.GONE', 'Voltar à tela inicial', 'Fechar pesquisa e limpar filtro', 'IME_ACTION_SEARCH', 'clearSearch.isEnabled = true'):
            self.assertIn(marker,s)
    def test_cached_local_search(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('if (changed) refreshAppNames()',s)
        self.assertIn('if (drawer && searchExpanded) {',s)
        self.assertIn('else { filterDrawer(); renderPages(); grid.setSelection(0) }',s)
        self.assertIn('drawerGeometryDirty = true',s)
        part=s.split('private fun filterDrawer()')[1].split('private fun showDrawerIndex()')[0]
        self.assertIn('drawerController.results(',part)
        self.assertIn('LauncherDrawerPolicy.filter(drawerEntries, query)',(L/'LauncherDrawerController.kt').read_text())
        for marker in ('renderDock()', 'renderFolders()', 'renderPages()', 'loadApps('):
            self.assertNotIn(marker,part)
    def test_index_uses_current_results(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertEqual(s.count('LauncherDrawerPolicy.sections(adapter.drawerResults.map { it.label })'),2)
        self.assertIn('grid.setSelection(position)',s)
        self.assertIn('drawerIndex.isEnabled = adapter.items.isNotEmpty()',s)
        self.assertIn('grid.isFastScrollEnabled = drawer',s)
    def test_home_catalog_and_order_preserved(self):
        s=(L/'LauncherActivity.kt').read_text(); a=(L/'LauncherApps.kt').read_text()
        self.assertIn('favorites.components().mapNotNull { key -> appsByComponent[key] }',s)
        self.assertIn('collator.compare(a.label, b.label)',a)
        p=(L/'LauncherDrawerPolicy.kt').read_text()
        self.assertIn('Normalizer.Form.NFD',p)
        self.assertIn('tokens.all',p)
    def test_mirror_and_history(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'tool/android/launcher_home'/p.name).read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release425,\n  _release424,'),2)
