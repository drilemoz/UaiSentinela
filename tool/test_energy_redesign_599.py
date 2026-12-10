import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MODULE = ROOT / 'lib/modules/meu_celular'
NATIVE = ROOT / 'tool/android'

class EnergyRedesign(unittest.TestCase):
    def test_layout_split_and_theme(self):
        main = (MODULE/'meu_celular_screen.dart').read_text()
        ui = (MODULE/'energy_ui.dart').read_text()
        for token in ('Central de Energia', 'CircularProgressIndicator', 'EnergyGrid', '_dashboard()', '_lab()', '_historyPage()', 'EnergyTheme', 'backOnLeft: true'):
            self.assertIn(token, main)
        self.assertIn('Theme(data: base.copyWith', ui)
        self.assertIn('MediaQuery.textScalerOf(context)', ui)
        self.assertIn('return Wrap(spacing: 8, runSpacing: 8', ui)
    def test_real_power_bank_and_durations(self):
        for path in (MODULE/'meu_celular_screen.dart', MODULE/'energy_ui.dart', NATIVE/'MainActivity.kt', NATIVE/'meucelular/BatteryArchive.kt', NATIVE/'meucelular/BatteryWatchService.kt'):
            self.assertIn('Power Bank', path.read_text())
        self.assertIn('targetMinutes > 0', (MODULE/'energy_run.dart').read_text())
        self.assertIn('if (minutes == 0) 1440 else minutes', (NATIVE/'meucelular/BatteryWatchService.kt').read_text())
    def test_unified_history_and_measured_graph(self):
        main = (MODULE/'meu_celular_screen.dart').read_text()
        native = (MODULE/'background_energy_screen.dart').read_text()
        self.assertIn('_allHistory => [..._history, ..._nativeHistory]', main)
        self.assertIn('myPhoneTestDetails', main)
        self.assertIn('EnergyExport.share(_allHistory.map', main)
        self.assertIn('ma: sample.currentMa', main)
        self.assertIn('ma: sample.currentMa', native)
        self.assertIn('EnergyCurrentChart', native)
        self.assertIn('Ver relatório', native)
    def test_pairing_hidden_until_request(self):
        remote = (MODULE/'remote_battery_screen.dart').read_text()
        self.assertIn('showModalBottomSheet<String>', remote)
        self.assertIn('Adicionar aparelho', remote)
        self.assertIn('Escanear QR Code', remote)
        self.assertIn('Inserir código privado', remote)
        self.assertIn('obscureText: true', remote)

if __name__ == '__main__': unittest.main()
