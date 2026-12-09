"""Page integration contracts; actual Android UI requires device testing."""
import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
L = ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher421(unittest.TestCase):
    def test_legacy_and_bounds(self):
        s=(L/'LauncherPagePolicy.kt').read_text()
        self.assertIn('if (page == 0) "favorites"',s)
        self.assertIn('MAX_PAGES = 5',s)
        self.assertIn('count in 2..MAX_PAGES && empty',s)
        self.assertIn('item in destination || destination.size >= limit',s)
    def test_persistence_and_atomic_move(self):
        s=(L/'LauncherFavorites.kt').read_text()
        for marker in ('"page_count", 1','"selected_page", 0','LauncherPagePolicy.key(index)', 'writeSlots(edit, page(), next)', 'LauncherPagePolicy.transfer(components(source), components(target)', 'if (move) writeSlots(edit, source', 'edit.apply()', 'getOrDefault(false)', 'LauncherPagePolicy.canRemoveLast(count, empty)'):
            self.assertIn(marker,s)
    def test_navigation_and_isolation(self):
        s=((L/'LauncherActivity.kt').read_text() + (L/'LauncherHomePages.kt').read_text() + (L/'LauncherPageDialogs.kt').read_text())
        for marker in ('installPageGesture(pageIndicator)', 'stepPage(-1)', 'stepPage(1)', 'if (drawer || localDrag != null || !favorites.selectPage(index)) return', 'pageBar.visibility = if (!drawer && policy.visible(appearance.pageIndicatorVisibility, appearance.desktop, count, organizing)) View.VISIBLE else View.GONE', 'grid.setSelection(0)', '12 -> managePages()', 'favorites.transfer(app.component, pages[which], move)', 'if (pinned) actions.add("Mover para outra página"', 'Excluir página vazia'):
            self.assertIn(marker,s)
        self.assertNotIn('installPageGesture(grid)',s)
    def test_mirrors(self):
        for f in L.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(ROOT/'tool/android/launcher_home'/f.name).read_bytes())
    def test_history(self):
        self.assertEqual((ROOT/'lib/screens/app_info_history_panels.dart').read_text().count('_release421,\n  _release420,'),2)
