from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela'
class BatterySync457(unittest.TestCase):
    def test_consent(self):
        c=(T/'LauncherSyncCenter.kt').read_text();s=(T/'LauncherSyncClient.kt').read_text()
        self.assertIn('booleanArrayOf(false, false, false, false, false, false, false)',c)
        self.assertIn('setView(choices(names',c)
        self.assertIn('setPositiveButton("Confirmar")',c)
        self.assertIn('if (basicBattery || advancedBattery)',s)
        self.assertIn('if (basicBattery) it.put("telemetry", batteryBasic(snapshot))',s)
        self.assertIn('if (advancedBattery) it.put("batteryDetails", batteryAdvanced(snapshot))',s)
        self.assertIn('pending.has("telemetry") != basicBattery || pending.has("batteryDetails") != advancedBattery',s)
    def test_contract(self):
        s=(T/'LauncherSyncClient.kt').read_text()
        basic,advanced=s.split('private fun batteryBasic(',1)[1].split('private fun batteryAdvanced(',1)
        advanced=advanced.split('private fun resourceSnapshot(',1)[0]
        for k in ('consent','batteryPercent','charging','batteryTemperatureC','network'):self.assertIn(f'.put("{k}"',basic)
        for k in ('consent','voltageMv','currentUa','chargeCounterUah','health','source','status','technology'):self.assertIn(f'.put("{k}"',advanced)
        self.assertIn('.put("network", "unknown")',basic)
        self.assertIn('rawNowMicroA',advanced)
        self.assertNotIn('currentMa',advanced)
        self.assertIn('JSONObject.NULL',advanced)
    def test_reader_and_mirrors(self):
        p=R/'tool/android/meucelular/BatteryReader.kt'
        self.assertIn('BatteryManager.EXTRA_HEALTH',p.read_text())
        self.assertIn('BatteryManager.EXTRA_TECHNOLOGY',p.read_text())
        self.assertEqual(p.read_bytes(),(A/'meucelular/BatteryReader.kt').read_bytes())
        for n in ('LauncherSyncCenter.kt','LauncherSyncClient.kt'):
            self.assertEqual((T/n).read_bytes(),(A/'launcher'/n).read_bytes())
