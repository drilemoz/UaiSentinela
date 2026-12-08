import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ACTIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela'
TEMPLATE = ROOT / 'tool/android'

class MeuCelularTests(unittest.TestCase):
    def test_native_templates_match(self):
        for name in ['MainActivity.kt', 'meucelular/BatteryReader.kt', 'meucelular/BatteryCurrentMath.kt', 'meucelular/BatteryTelemetry.kt']:
            self.assertEqual((ACTIVE / name).read_bytes(), (TEMPLATE / name).read_bytes())

    def test_bootstrap_copies_port(self):
        self.assertIn('tool/android/meucelular/', (ROOT / 'tool/bootstrap_android.sh').read_text())

    def test_health_uses_same_reader(self):
        native = (TEMPLATE / 'MainActivity.kt').read_text()
        self.assertIn('"myPhoneBattery"', native)
        self.assertIn('val energy = BatteryReader.sharedSnapshot(this)', native)
        self.assertIn('val batteryCurrentMa = energy["currentMa"]', native)
        self.assertNotIn('abs(it.toDouble()) / 1000.0', native)

    def test_entry_and_lifecycle(self):
        home = (ROOT / 'lib/screens/home_screen_redesign.dart').read_text()
        screen = (ROOT / 'lib/modules/meu_celular/meu_celular_screen.dart').read_text()
        self.assertIn('const MeuCelularScreen()', home)
        self.assertIn("_reader.read()", screen)
        self.assertIn("'myPhoneBattery'", (ROOT / 'lib/modules/meu_celular/battery_snapshot_reader.dart').read_text())
        self.assertIn('AppLifecycleState.resumed', screen)
        self.assertIn('_timer?.cancel()', screen)
        self.assertIn('ModalRoute.of(context)?.isCurrent != true', screen)
        self.assertIn('|| _busy ||', screen)

    def test_no_new_permissions(self):
        self.assertEqual((ROOT / 'tool/AndroidManifest.xml').read_bytes(), (ROOT / 'android/app/src/main/AndroidManifest.xml').read_bytes())
