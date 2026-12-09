import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class Performance523(unittest.TestCase):
    def test_warm_only_on_drawer(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertEqual(a.count('icons.prewarm('),1)
        self.assertIn('LauncherMemoryPolicy.shouldPrewarm(active, drawer, searchExpanded, loaded, warmPressured)',a)
        self.assertIn('handler.postDelayed(drawerWarm, LauncherMemoryPolicy.WARM_DELAY_MS)',a)
        self.assertIn('handler.removeCallbacks(drawerWarm)\n        icons.stopPrewarm()',a)
        self.assertIn('if (changed) animateDrawerContent()\n        if (changed) scheduleDrawerWarm()',a)
        self.assertIn('active = false\n        scheduleDrawerWarm()',a)
        self.assertIn('if (!searchExpanded) homeRecentSearch = false\n        scheduleDrawerWarm()',a)
    def test_cancel_speculation_before_and_after_decode(self):
        s=(L/'LauncherIcons.kt').read_text().split('fun prewarm(')[1].split('fun suspend()')[0]
        guard='run == warmGeneration && ticket == epoch.get() && !suspended && !destroyed'
        self.assertEqual(s.count(guard),2)
        self.assertIn('LauncherMemoryPolicy.warmBatch(budget, side)',s)
        self.assertIn('++warmGeneration',s)
        self.assertIn('@Volatile private var warmGeneration',(L/'LauncherIcons.kt').read_text())
    def test_recent_index_only_on_catalog_changes(self):
        a=(L/'LauncherActivity.kt').read_text()
        f=(L/'LauncherDrawerController.kt').read_text().split('fun results(')[1]
        self.assertIn('if (recent) recentInstalled.filterNot',f)
        self.assertNotIn('sortedByDescending',f)
        self.assertIn('recentInstalled = displayed.filter',(L/'LauncherDrawerController.kt').read_text().split('fun replaceCatalog(')[1])
        self.assertIn('drawerController.replaceCatalog(displayed)',a.split('private fun refreshAppNames()')[1])
    def test_memory_pressure_disables_speculation(self):
        a=(L/'LauncherActivity.kt').read_text()
        for method in ('override fun onTrimMemory','override fun onLowMemory'):
            self.assertIn('trimLauncherCaches(',a.split(method)[1].split('\n    }')[0])
        self.assertIn('warmPressured = true',a.split('private fun trimLauncherCaches')[1].split('\n    }')[0])
        self.assertIn('warmPressured = false',a.split('override fun onResume()')[1].split('override fun onPause()')[0])
