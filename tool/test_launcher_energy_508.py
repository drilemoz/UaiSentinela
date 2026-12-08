"""Static guards for one energy sample shared across the HOME surfaces."""
from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
L = ROOT / 'tool/android/launcher_home'

class Energy508(unittest.TestCase):
    def test_opt_in_and_action(self):
        self.assertIn('ENERGY("energy", "Energia e autonomia")', (L/'LauncherWidgetPolicy.kt').read_text())
        strip = (L/'LauncherWidgetStrip.kt').read_text()
        self.assertIn('if (energy) it.setOnClickListener { onEnergy() }', strip)
        self.assertIn('config.widget == HomeWidget.ENERGY && widgetText != null', strip)
        self.assertIn('if (!energyVisible()) return', strip)
        self.assertIn('HomeWidget.NONE, HomeWidget.ENERGY -> null', strip)
        self.assertNotIn('BatteryReader', strip)
        self.assertNotIn('BatteryWatchService', strip)

    def test_single_sample_and_demand(self):
        home = (L/'LauncherActivity.kt').read_text()
        self.assertIn('batteryVisible() || energyDialog != null || clockDialog != null || widgetStrip.energyVisible()', home)
        self.assertIn('if (energyDialog == null && clockDialog == null && !batteryVisible() && !widgetStrip.energyVisible() && !desktopChargingVisible())', home)
        refresh = home.split('private fun refreshTelemetry(')[1].split('private fun showEnergy()')[0]
        self.assertEqual(refresh.count('BatteryReader.sharedSnapshot(this)'), 1)
        self.assertEqual(refresh.count('BatteryReader.snapshot(this)'), 1)
        self.assertLess(refresh.index('energyDialog?.render(reading'), refresh.index('widgetStrip.renderEnergy(reading)'))
        self.assertLess(refresh.index('widgetStrip.renderEnergy(reading)'), refresh.index('if (!batteryVisible()) return'))
        self.assertIn('widgetStrip.render(widgetConfig, drawer)\n                    lastBatteryRefresh = null', home)

    def test_sensor_diagnostic_is_existing_data(self):
        reading = (L/'LauncherEnergyReading.kt').read_text()
        dialog = (L/'LauncherEnergyDialog.kt').read_text()
        self.assertIn('snapshot?.get("currentDiagnostic")', reading)
        self.assertIn('reading.sensorDiagnostic.orEmpty()', dialog)
        self.assertIn('if (reading.sensorDiagnostic == null) View.GONE', dialog)
        self.assertNotIn('BatteryReader', dialog)
