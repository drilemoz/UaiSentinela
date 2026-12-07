"""Memory lifecycle contracts; real process pressure requires an Android device."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher438(unittest.TestCase):
    def setUp(self):
        self.icons=(L/'LauncherIcons.kt').read_text()
        self.activity=(L/'LauncherActivity.kt').read_text()
    def test_adaptive_and_pressure(self):
        for x in ('manager?.memoryClass','manager?.isLowRamDevice','LauncherMemoryPolicy.iconBudget','LauncherMemoryPolicy.pressureBudget','cache.resize(minOf(cache.maxSize(), limit))'):
            self.assertIn(x,self.icons)
        self.assertNotIn('.recycle()',self.icons)
    def test_stop_and_resume(self):
        stop=self.activity.split('override fun onStop()')[1].split('override fun onActivityResult')[0]
        self.assertIn('icons.suspend()',stop)
        resume=self.activity.split('override fun onResume()')[1].split('override fun onPause()')[0]
        for x in ('icons.resume()','else if (refreshIcons)','adapter.notifyDataSetChanged()','renderDock()'):
            self.assertIn(x,resume)
        for x in ('suspended = true','epoch.incrementAndGet()','executor.queue.clear()','main.removeCallbacksAndMessages(null)','cache.resize(budget)','destroyed = true'):
            self.assertIn(x,self.icons)
    def test_late_posts(self):
        self.assertIn('ticket != epoch.get() || suspended || destroyed',self.icons)
        self.assertIn('ticket == epoch.get() && !suspended && !destroyed',self.icons)
        self.assertIn('target.get() == null',self.icons)
    def test_widget_cache_and_catalog(self):
        self.assertIn('removeOnCancelPolicy = true', self.activity)
        self.assertIn('externalWidget.trimPreviews(level)', self.activity)
        self.assertIn('override fun onLowMemory()', self.activity)
        host=(L/'LauncherExternalWidget.kt').read_text()
        self.assertIn('pickerAdapter?.trim(level)',host)
        self.assertIn('pickerAdapter = null',host)
        self.assertIn('cache.resize(minOf(cache.maxSize(), limit))',(L/'LauncherWidgetPickerAdapter.kt').read_text())
    def test_mirror(self):
        for f in L.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/f.name).read_bytes())
