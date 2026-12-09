import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]; L=R/'tool/android/launcher_home'
class Performance498(unittest.TestCase):
    def test_cancel_recycled_and_idle_worker(self):
        s=(L/'LauncherIcons.kt').read_text(); p=(L/'LauncherMemoryPolicy.kt').read_text()
        for x in ('@Volatile var cancelled', 'token.cancelled || target.get()?.tag !== token','executor.queue.removeIf','unbind(view)','allowCoreThreadTimeOut(true)','!token.cancelled','WeakReference(view)'):
            self.assertIn(x,s)
        self.assertIn('ICON_QUEUE_LIMIT = 128',p)
        self.assertIn('ICON_IDLE_SECONDS = 15L',p)
        self.assertIn('icons.unbind(image)',(L/'LauncherAppsAdapter.kt').read_text())
    def test_pack_and_folder_lifecycle(self):
        s=(L/'LauncherIcons.kt').read_text(); a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('if (suspended && !destroyed) executor.execute',s)
        self.assertIn('if (manager?.isLowRamDevice == true) { pack = null;',s)
        self.assertIn('val pack = if (individual) currentPack() else null',s)
        self.assertIn('renderDock()\n            renderFolders()',a)
    def test_battery_and_catalog(self):
        a=(L/'LauncherActivity.kt').read_text(); p=(L/'LauncherRefreshPolicy.kt').read_text()
        for x in ('LauncherRefreshPolicy.catalogFresh','LauncherRefreshPolicy.remaining(lastBatteryRefresh','!forceBattery && !LauncherRefreshPolicy.due(lastBatteryRefresh','lastBatteryRefresh = now'):
            self.assertIn(x,a)
        self.assertIn('CATALOG_FALLBACK_MS = 60_000L',p)
        self.assertIn('CATALOG_REGISTERED_MS = 300_000L',p)
        self.assertIn('if (!active) return null',p)
