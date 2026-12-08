"""Static HOME energy integration contracts (not Android instrumentation)."""
from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
NATIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher409(unittest.TestCase):
    def test_entry_and_shared_tick(self):
        s = (NATIVE/'LauncherActivity.kt').read_text()
        for marker in ('setOnClickListener { showEnergy() }', '5 -> showEnergy()', 'energyDialog?.render(reading', 'handler.postDelayed(this, it)', 'energyDialog == null && clockDialog == null && !batteryVisible() && !widgetStrip.energyVisible()', 'energyDialog?.dialog?.dismiss()', 'setOnDismissListener'):
            self.assertIn(marker, s)
        self.assertEqual(s.count('BatteryReader.snapshot(this)'), 1)
    def test_no_extra_timer_or_flutter(self):
        s = (NATIVE/'LauncherEnergyDialog.kt').read_text()
        for marker in ('ScrollView(activity)', 'setNeutralButton("Atualizar", null)'): 
            self.assertIn(marker,s)
        for marker in ('Handler(', 'startService(', 'FlutterActivity', 'BatteryReader.snapshot'):
            self.assertNotIn(marker,s)
    def test_real_values_and_net_power(self):
        s = (NATIVE/'LauncherEnergyReading.kt').read_text()
        for marker in ('batteryNetPowerW','voltageMv','currentSource','currentWarning','BatteryTimeEstimate.Estimate','isFinite()', 'Previsão indisponível'):
            self.assertIn(marker,s)
        self.assertIn('não a produção do painel solar', (NATIVE/'LauncherEnergyDialog.kt').read_text())
    def test_mirrors(self):
        for f in NATIVE.glob('*.kt'):
            self.assertEqual(f.read_bytes(), (ROOT/'tool/android/launcher_home'/f.name).read_bytes())
