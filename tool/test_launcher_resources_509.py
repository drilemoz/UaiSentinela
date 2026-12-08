from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Resources509(unittest.TestCase):
    def test_existing_sample_and_cadence(self):
        s=(L/'LauncherWidgetStrip.kt').read_text()
        self.assertEqual(s.count('SharedDeviceResources.snapshot(activity)'),1)
        self.assertIn('LauncherResourceReading(resources.availableMemory, resources.totalMemory)',s)
        self.assertIn('LauncherResourceReading(resources.availableStorage, resources.totalStorage)',s)
        self.assertIn('HomeWidget.DEVICE -> LauncherRefreshPolicy.DEVICE_MS',s)
        self.assertNotIn('Handler(',s)
    def test_routes(self):
        s=(L/'LauncherWidgetStrip.kt').read_text()
        self.assertIn('if (device) it.setOnClickListener { onModule(LauncherModule.DEVICE) }',s)
        self.assertIn('if (uptime) it.setOnClickListener { onModule(LauncherModule.HEALTH) }',s)
    def test_resume_and_mirror(self):
        s=(L/'LauncherActivity.kt').read_text().split('override fun onResume()')[1].split('override fun onPause()')[0]
        self.assertLess(s.index('widgetStrip.invalidateReading()'),s.index('restartTelemetry()'))
        for n in ('LauncherResourceReading.kt','LauncherWidgetStrip.kt','LauncherActivity.kt','LauncherWidgetSettings.kt'):
            self.assertEqual((L/n).read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/n).read_bytes())
