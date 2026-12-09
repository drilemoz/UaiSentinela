"""Contracts for metadata-only discovery and bounded asynchronous icon loading."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
N = R / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher412(unittest.TestCase):
    def test_metadata_only(self):
        s = (N/'LauncherApps.kt').read_text()
        self.assertIn('resolved.loadLabel(pm)', s)
        self.assertNotIn('loadIcon(', s)
        self.assertNotIn('Drawable', s)
    def test_bounded_icons(self):
        s = (N/'LauncherIcons.kt').read_text()
        for marker in ('LauncherMemoryPolicy.iconBudget', 'allocationByteCount', 'ArrayBlockingQueue<Runnable>(LauncherMemoryPolicy.ICON_QUEUE_LIMIT)', 'pm.getActivityIcon(target)', 'WeakReference(view)', 'it.tag === token', 'ticket != epoch.get()', 'Bitmap.Config.ARGB_8888', 'cache.evictAll()', 'executor.shutdownNow()'):
            self.assertIn(marker, s)
    def test_invalidation_and_lifecycle(self):
        s = (N/'LauncherActivity.kt').read_text()
        for marker in ('appsDirty', 'LauncherRefreshPolicy.catalogFresh', 'Intent.ACTION_PACKAGE_ADDED', 'Intent.ACTION_PACKAGE_REMOVED', 'Intent.ACTION_PACKAGE_CHANGED', 'Intent.ACTION_PACKAGE_REPLACED', 'ContextCompat.RECEIVER_NOT_EXPORTED', 'unregisterReceiver(packageChanges)', 'appLoad?.cancel(true)', 'icons.destroy()', 'icons.trim(level)', 'ticket != generation'):
            self.assertIn(marker, s)
    def test_visible_bind_and_index(self):
        s = (N/'LauncherActivity.kt').read_text() + '\n' + (N/'LauncherAppsAdapter.kt').read_text() + '\n' + (N/'LauncherDockRenderer.kt').read_text()
        self.assertIn('displayed.associateBy { it.component }', s)
        self.assertEqual(s.count('appsByComponent[key]'), 2)
        self.assertEqual(s.count('icons.bind('), 3)
        self.assertIn('LauncherFolderPolicy.preview(folder.members)', s)
        self.assertNotIn('app.icon', s)
    def test_mirror(self):
        for f in N.glob('*.kt'):
            self.assertEqual(f.read_bytes(), (R/'tool/android/launcher_home'/f.name).read_bytes())
