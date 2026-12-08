"""Demand-driven HOME telemetry and package burst coalescing; static contracts."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher439(unittest.TestCase):
    def setUp(self):
        self.s=(L/'LauncherActivity.kt').read_text()
        self.w=(L/'LauncherWidgetStrip.kt').read_text()
    def test_demand(self):
        for marker in ('active, dashboardClockVisible(), batteryVisible() || energyDialog != null', 'widgetStrip.refreshDelay()', 'if (active && telemetryDelay() != null) handler.post(tick)', 'telemetryDelay()?.let { handler.postDelayed(this, it) }', 'if (energyDialog == null && clockDialog == null && !batteryVisible() && !widgetStrip.energyVisible() && !desktopChargingVisible()) { lastBatteryRefresh = null; return }'):
            self.assertIn(marker,self.s)
        self.assertNotIn('handler.postDelayed(this, 15_000)', self.s)
    def test_lifecycle(self):
        for start,end in [('override fun onResume()', 'override fun onPause()'),('private fun renderMode()', 'private fun tileWidth'),('private fun showEnergy()', 'private inner class AppsAdapter')]:
            self.assertIn('restartTelemetry()', self.s.split(start)[1].split(end)[0])
        self.assertIn('energyDialog = null; restartTelemetry()', self.s)
        pause=self.s.split('override fun onPause()')[1].split('override fun onDestroy()')[0]
        self.assertIn('handler.removeCallbacks(tick)',pause)
        self.assertIn('handler.removeCallbacks(packageReload)',pause)
    def test_widget_cadence(self):
        for marker in ('HomeWidget.DEVICE -> LauncherRefreshPolicy.DEVICE_MS','HomeWidget.UPTIME -> LauncherRefreshPolicy.UPTIME_MS','LauncherRefreshPolicy.due(lastRefresh, now, interval)','lastRefresh = null','if (target.text.toString() != value) target.text = value'):
            self.assertIn(marker,self.w)
        self.assertNotIn('refresh()',self.w.split('fun render(')[1].split('private fun tile')[0])
    def test_package_coalescing(self):
        receiver=self.s.split('private val packageChanges')[1].split('private var backCallback')[0]
        for marker in ('appsDirty = true','generation++','appLoad?.cancel(true)','handler.removeCallbacks(packageReload)','handler.postDelayed(packageReload, LauncherRefreshPolicy.PACKAGE_DELAY_MS)'):
            self.assertIn(marker,receiver)
        self.assertNotIn('loadApps(force = true)',receiver)
        self.assertIn('if (active && appsDirty) loadApps(force = true)',self.s)
    def test_mirror(self):
        for f in L.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/f.name).read_bytes())
