from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
L = ROOT / 'tool/android/launcher_home'
A = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'

class Maps510(unittest.TestCase):
    def test_map_widget_has_no_polling(self):
        policy = (L / 'LauncherWidgetPolicy.kt').read_text()
        strip = (L / 'LauncherWidgetStrip.kt').read_text()
        self.assertIn('MAPS("maps", "Mapas e localização")', policy)
        self.assertIn('if (maps) it.setOnClickListener { onModule(LauncherModule.MAPS) }', strip)
        self.assertIn('HomeWidget.MAPS -> null', strip)
        self.assertNotIn('LocationManager', strip)
        self.assertIn("'maps' => const MapWorkspaceShell()", (ROOT / 'lib/app/launcher_module_routes.dart').read_text())

    def test_background_cache(self):
        self.assertIn('if (LauncherMemoryPolicy.clearQueryCache(active, level)) drawerResultCache.clear()', (L / 'LauncherActivity.kt').read_text())

    def test_expected_sensor_failure(self):
        screen = (ROOT / 'lib/screens/map_monitoring_screen.dart').read_text()
        self.assertIn('if (_compassUnavailable) return;', screen)
        self.assertIn("error.code == 'compass_unavailable'", screen)
        self.assertIn('_compassReading = null;', screen)
        self.assertIn('_smoothedSensorHeading = null;', screen)
        self.assertIn('_compassUnavailable = true;', screen)

    def test_weather_backoff(self):
        service = (ROOT / 'lib/services/map_weather_service.dart').read_text()
        self.assertIn('!force && retryAfter != null && now.isBefore(retryAfter)', service)
        self.assertIn("error.message == 'HTTP 503'", service)
        self.assertIn('_retryAutomaticAfter = DateTime.now().add(const Duration(minutes: 10));', service)
        self.assertIn('_retryAutomaticAfter = null;', service)

    def test_mirrors(self):
        for name in ('LauncherWidgetPolicy.kt', 'LauncherWidgetStrip.kt', 'LauncherWidgetSettings.kt', 'LauncherActivity.kt'):
            self.assertEqual((L/name).read_bytes(), (A/name).read_bytes())
