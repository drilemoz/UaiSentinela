import json
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MODULE = ROOT / 'lib/modules/meu_celular'

class LabContracts(unittest.TestCase):
    def test_native_monotonic_clock(self):
        template = ROOT / 'tool/android/meucelular/BatteryReader.kt'
        active = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/meucelular/BatteryReader.kt'
        self.assertEqual(template.read_bytes(), active.read_bytes())
        self.assertIn('put("elapsedMs", SystemClock.elapsedRealtime())', template.read_text())
    def test_lifecycle_and_history(self):
        screen = (MODULE / 'meu_celular_screen.dart').read_text()
        self.assertIn('Interrompido: aplicativo em segundo plano', screen)
        self.assertIn('Interrompido: tela fechada', screen)
        self.assertIn('run.elapsedMs - _lastCheckpointMs >= 15000', screen)
        self.assertIn('_historyStore.save(', screen)
        store = (MODULE / 'energy_history.dart').read_text()
        self.assertIn('temporary.rename(file.path)', store)
        self.assertIn('flush: true', store)
        self.assertIn('take(80)', store)
    def test_measurement_policy(self):
        math = (MODULE / 'energy_run.dart').read_text()
        self.assertIn('dt <= 10000', math)
        self.assertIn('if (a != null && b != null && sameMode)', math)
        self.assertIn('(a + b) / 2 * dt', math)
        self.assertIn('elapsedMs < 600000', math)
    def test_metadata(self):
        version_line = next(line for line in (ROOT / 'pubspec.yaml').read_text().splitlines() if line.startswith('version: '))
        version, build = version_line.split(': ', 1)[1].split('+')
        self.assertGreaterEqual(int(build), 391)
        for name in ['app_identity.json', 'github-manager.json']:
            data = json.loads((ROOT / name).read_text())
            self.assertEqual((data['version'], data['build']), (version, int(build)))

if __name__ == '__main__':
    unittest.main()
