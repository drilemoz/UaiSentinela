from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Dedup520(unittest.TestCase):
    def test_battery_adapter(self):
        reader=(R/'lib/modules/meu_celular/battery_snapshot_reader.dart').read_text()
        self.assertIn("invokeMapMethod<Object?, Object?>('myPhoneBattery')", reader)
        self.assertIn('raw == null ? null : BatterySnapshot.fromMap(raw)', reader)
        for path in ('lib/modules/meu_celular/meu_celular_screen.dart','lib/screens/clock_dashboard_screen.dart'):
            s=(R/path).read_text()
            self.assertIn('BatterySnapshotReader()',s)
            self.assertIn('await _reader.read()',s)
            self.assertNotIn("'myPhoneBattery'",s)
        self.assertNotIn('Timer',reader)
    def test_shared_sync_policy(self):
        s=(L/'LauncherSyncCenter.kt').read_text()
        self.assertEqual(s.count('LauncherSyncPolicy.linkState('),2)
        self.assertEqual(s.count('LauncherSyncPolicy.confirmedLabel('),2)
        self.assertIn('linkState == LauncherSyncPolicy.LinkState.SAVED && authenticated -> "Conectado"',s)
        self.assertIn('val expired = linkState != LauncherSyncPolicy.LinkState.SAVED',s)
        local=s.split('fun localStatus()')[1].split('fun show(')[0]
        self.assertNotIn('"Conectado"',local)
        self.assertNotIn('LauncherSyncClient.report(',local)
    def test_mirrors_and_permissions(self):
        for name in ('LauncherSyncPolicy.kt','LauncherSyncCenter.kt'):
            self.assertEqual((L/name).read_bytes(),(A/name).read_bytes())
        self.assertEqual((R/'tool/AndroidManifest.xml').read_bytes(),(R/'android/app/src/main/AndroidManifest.xml').read_bytes())
