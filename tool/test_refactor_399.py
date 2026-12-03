"""Regression contracts for APK 8 diagnostics and the second structural refactor."""
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[1]

class Refactor399(unittest.TestCase):
    def test_apk8_fatal_infos(self):
        module = ROOT / 'lib/modules/meu_celular'
        snap = (module / 'battery_snapshot.dart').read_text()
        remote = (module / 'remote_battery_screen.dart').read_text()
        history = (module / 'remote_energy_history.dart').read_text()
        self.assertRegex(snap, r'accuracy > 10000\)\s*\{\s*return null;\s*\}')
        for condition, action in [('level <= _limits.low', '_low = true;'), ('level >= _limits.low + 5', '_low = false;'), ('temp >= _limits.hot', '_hot = true;'), ('temp <= _limits.hot - 3', '_hot = false;')]:
            self.assertRegex(remote, re.escape(condition) + r'\)\s*\{\s*' + re.escape(action))
        self.assertRegex(remote, r'if \(mounted && epoch == _epoch\)\s*\{\s*setState\(')
        self.assertIn('onError: (Object _, StackTrace _) {}', history)
        self.assertIn('flutter analyze --fatal-infos --fatal-warnings', (ROOT / '.github/workflows/android-apk.yml').read_text())

    def test_parts_and_private_telemetry(self):
        screens = ROOT / 'lib/screens'
        for parent, names in [('map_monitoring_screen.dart', ['map_monitoring_screen_telemetry_widgets.dart']), ('monitor_screen.dart', ['monitor_screen_components_actions.dart', 'monitor_screen_components_dashboard.dart'])]:
            src = (screens / parent).read_text()
            for name in names:
                self.assertEqual(src.count(f"part '{name}';"), 1)
                self.assertTrue((screens / name).read_text().startswith(f"part of '{parent}';"))
        telemetry = (screens / 'map_monitoring_screen_telemetry_widgets.dart').read_text()
        self.assertIn('extension _MapMonitoringTelemetrySupport on _MapMonitoringScreenState', telemetry)
        self.assertNotIn('setState(', telemetry)
        for method in ['_showGpsDetails', '_showSpeedDetails', '_showAltitudeDetails', '_showWeatherDetails', '_showCompassDetails']:
            self.assertIn(f'Future<void> {method}()', telemetry)
            self.assertNotIn(f'Future<void> {method}()', (screens / 'map_monitoring_screen.dart').read_text())

if __name__ == '__main__':
    unittest.main()
