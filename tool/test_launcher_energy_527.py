from pathlib import Path
import unittest
R = Path(__file__).resolve().parents[1]
L = R/'tool/android/launcher_home'
A = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Energy527(unittest.TestCase):
    def test_mirrors(self):
        for f in ('LauncherActivity.kt','LauncherEnergyReading.kt','LauncherClockDialog.kt'):
            self.assertEqual((L/f).read_bytes(), (A/f).read_bytes())
    def test_home_demand_and_configuration(self):
        s = (L/'LauncherActivity.kt').read_text()
        for x in ('desktopChargingVisible()', 'favorites.page() == 0 && names.clockVisible()', 'homeExtras.getBoolean("charging", true)', 'putBoolean("charging", selected[2])', 'reading.homeChargingSummary', 'if (chargingText == null) View.GONE else View.VISIBLE', 'wallpaperLabel(desktopCharging, design.text)'):
            self.assertIn(x,s)
    def test_cards_and_real_readings(self):
        s = (L/'LauncherClockDialog.kt').read_text()
        for x in ('energyProgress.progress = it','reading.chargeStatus','reading.currentLabel','reading.temperatureLabel','reading.powerLabel','value.removePrefix("AL Sistemas\\n")','Estado local, sem confirmar conexão ativa.'):
            self.assertIn(x,s)
        self.assertNotIn('BatteryReader',s)
    def test_no_synthetic_charge(self):
        s = (L/'LauncherEnergyReading.kt').read_text()
        for x in ('chargingIndicator','statusCode','pluggedCode','if (!charging && !connected) return null','if (target == "CHARGE") estimate else "Estimando…"'):
            self.assertIn(x,s)
