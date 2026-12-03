import unittest
from pathlib import Path
from xml.etree import ElementTree as ET
R = Path(__file__).resolve().parents[1]
T = R / 'tool/android/meucelular'
A = R / 'android/app/src/main/kotlin/alsistemas/uaisentinela/meucelular'

class BatteryEstimateContracts(unittest.TestCase):
    def test_native_mirrors_and_bootstrap(self):
        for name in ('BatteryReader.kt', 'BatteryWatchService.kt', 'BatteryTimeEstimate.kt', 'BatteryStatusIcon.kt'):
            self.assertEqual((T/name).read_bytes(), (A/name).read_bytes())
        bootstrap = (R/'tool/bootstrap_android.sh').read_text()
        self.assertIn('tool/android/launcher/.', bootstrap)
        self.assertIn('ic_launcher.png', bootstrap)
        for file in (R/'tool/android/launcher').rglob('*.xml'):
            target = R/'android/app/src/main/res'/file.relative_to(R/'tool/android/launcher')
            self.assertEqual(file.read_bytes(), target.read_bytes())
            ET.parse(file)
    def test_notification_default_and_estimate(self):
        watch = (T/'BatteryWatchService.kt').read_text()
        for token in ('statusIcon.forPercent(percent)', 'builder.setSmallIcon(icon)', 'estimateTarget', 'estimateMinutes', '15_000L', 'Previsão indisponível'):
            self.assertIn(token, watch)
        reader = (T/'BatteryReader.kt').read_text()
        for token in ('BatteryTimeEstimate.calculate', 'computeChargeTimeRemaining()', 'selected > 0', 'chargeCounter'):
            self.assertIn(token, reader)
        screen = (R/'lib/modules/meu_celular/meu_celular_screen.dart').read_text()
        self.assertIn('sample?.estimateLabel', screen)
