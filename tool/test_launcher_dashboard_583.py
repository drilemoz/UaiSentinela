"""Static UI integration contracts; not instrumented device tests."""
from pathlib import Path
import unittest
R = Path(__file__).resolve().parents[1]
L = R/'tool/android/launcher_home'
A = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Dashboard583(unittest.TestCase):
    def test_native_clock_cards(self):
        s=(L/'LauncherClockDialog.kt').read_text()
        for x in ('LauncherHeaderIcons.Kind.REFRESH', 'weatherRefresh.isEnabled = !busy', 'Cache ·', 'desatualizado', 'openCard("Abrir detalhes da bateria") { dialog.dismiss(); openEnergy() }', 'openCard("Abrir central de sincronização AL Sistemas") { dialog.dismiss(); openSync() }'):
            self.assertIn(x,s)
        for x in ('openMaps()', 'action("Detalhes de energia', 'action("Abrir AL Sistemas'):
            self.assertNotIn(x,s)
    def test_weather_busy_and_lifecycle(self):
        s=(L/'LauncherActivity.kt').read_text()
        for x in ('clockDialog?.renderWeatherBusy(true)', 'clockDialog?.renderWeatherBusy(false)', 'panel.renderWeatherBusy(weatherTask != null)', 'weatherGeneration', 'weatherCache.refreshIfDue(force)', 'scheduleHomeWeather()'):
            self.assertIn(x,s)
    def test_flutter_cards(self):
        s=(R/'lib/screens/clock_dashboard_screen.dart').read_text()
        for x in ('trailing: IconButton(', "tooltip: 'Atualizar previsão'", 'onPressed: _weatherBusy ? null', 'onTap: () => Navigator.of(context).push<void>', 'const MeuCelularScreen()', 'onTap: _openSync', 'confirmedAt', 'pending', 'cached.updatedAt'):
            self.assertIn(x,s)
        self.assertNotIn('TextButton.icon',s)
    def test_optional_header_widget_uses_null_aware_element(self):
        # Build 88: --fatal-infos rejects the old redundant null check.
        s=(R/'lib/screens/clock_dashboard_screen.dart').read_text()
        self.assertIn('Widget? trailing',s)
        self.assertRegex(s,r'(?m)^\s*\?trailing,\s*$')
        self.assertNotIn('if (trailing != null) trailing,',s)
        self.assertIn('if (onTap != null) const Icon(Icons.chevron_right)',s)
    def test_energy_real_values_and_actions(self):
        s=(L/'LauncherEnergyDialog.kt').read_text()
        for x in ('reading.percent?.let { progress.progress = it }', 'reading.chargeStatus', 'reading.estimate', 'reading.details.toMap()', 'metricRow("Corrente líquida", "Temperatura")', 'metricRow("Tensão", "Potência líquida da bateria")', 'reading.warning', 'reading.sensorDiagnostic', 'DateFormat.getTimeFormat', 'LauncherHeaderIcons.Kind.CLOSE', 'LauncherHeaderIcons.Kind.REFRESH', 'dialog.dismiss(); openDevice()', 'dialog.dismiss(); openSettings()', 'não a produção do painel solar'):
            self.assertIn(x,s)
        for x in ('BatteryReader.snapshot','Handler(', 'android.widget.Button(activity)'):
            self.assertNotIn(x,s)
    def test_sync_layout_preserves_review(self):
        s=(L/'LauncherSyncCenter.kt').read_text()
        for x in ('Fechar sincronização', 'row(syncNow, sendReport)', 'row(configurePeriodic, stopPeriodic)', 'Último envio confirmado', 'Autorizar sincronização periódica?', 'confirmReport(sample)'):
            self.assertIn(x,s)
    def test_mirrors(self):
        for n in ('LauncherActivity.kt','LauncherClockDialog.kt','LauncherEnergyDialog.kt','LauncherHeaderIcons.kt','LauncherSyncCenter.kt'):
            self.assertEqual((L/n).read_bytes(),(A/n).read_bytes())
