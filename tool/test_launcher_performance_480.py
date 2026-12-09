import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]; L=R/'tool/android/launcher_home'
class Performance480(unittest.TestCase):
    def test_search_memoization(self):
        s=(L/'LauncherDrawerController.kt').read_text()
        self.assertIn('drawerResultCache.get(drawerEntries, query)',s)
        self.assertIn('drawerResultCache.clear()\n        drawerEntries =',s)
        self.assertIn('LauncherDrawerPolicy.page(filtered, pageIndex, drawerPageSize)',s)
    def test_stop_budget_and_invalidation(self):
        s=(L/'LauncherIcons.kt').read_text(); a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('clear(retain = true)',s)
        self.assertIn('cache.resize(minOf(cache.maxSize(), LauncherMemoryPolicy.stoppedBudget(budget)))',s)
        self.assertIn('LauncherMemoryPolicy.evictOnPressure(level)',s)
        self.assertIn('icons.invalidatePack()',a)
        self.assertIn('fun invalidatePack() { packRevision.incrementAndGet(); clear() }',s)
        self.assertIn('destroyed = true\n        clear()',s)
    def test_no_duplicate_mode_refresh(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('updateGridColumns(refresh = false)',s)
        self.assertIn('if (changed && refresh)',s)
        self.assertIn('if (grid.numColumns != count) grid.numColumns = count',s)
    def test_dock_seed_only_if_needed(self):
        s=(L/'LauncherActivity.kt').read_text(); d=(L/'LauncherDock.kt').read_text()
        self.assertIn('val seedDock = dock.needsSeed()',s)
        self.assertIn('if (seedDock) LauncherApps.defaultDock',(L/'LauncherAppCatalogLoader.kt').read_text())
        self.assertIn('fun needsSeed(): Boolean = !prefs.contains("dock")',d)
        self.assertIn('if (prefs.contains("dock")) return',d)
