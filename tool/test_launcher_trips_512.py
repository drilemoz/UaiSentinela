"""Regression contracts for the passive trip planning HOME entry."""
from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
L = ROOT / 'tool/android/launcher_home'
A = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'

class Trips512(unittest.TestCase):
    def test_existing_catalog_and_route(self):
        policy = (L / 'LauncherWidgetPolicy.kt').read_text()
        strip = (L / 'LauncherWidgetStrip.kt').read_text()
        self.assertIn('TRIPS(LauncherModule.TRIPS.id, LauncherModule.TRIPS.label)', policy)
        self.assertIn('TRIPS("module_trips", LauncherModule.TRIPS.label, LauncherModule.TRIPS)', policy)
        self.assertIn('if (trips) it.setOnClickListener { onModule(LauncherModule.TRIPS) }', strip)
        self.assertIn('LauncherModule.TRIPS.description', strip)
        routes = (ROOT / 'lib/app/launcher_module_routes.dart').read_text()
        self.assertIn("'trips' => const TripPlanningScreen()", routes)
        self.assertIn("TripPlanningScreen() => 'trips'", routes)

    def test_passive_widget(self):
        strip = (L / 'LauncherWidgetStrip.kt').read_text()
        self.assertIn('HomeWidget.TRIPS -> null', strip)
        for forbidden in ('LocationManager', 'requestLocationUpdates', 'PlannedBikeTripService', 'uaisentinela_planned_trips.json', 'startService(', 'postDelayed(', 'HttpURLConnection'):
            self.assertNotIn(forbidden, strip)
        self.assertIn('if (!rendered || config != next)', strip)
        self.assertIn('if (drawer || !config.visible) View.GONE else View.VISIBLE', strip)

    def test_settings_and_backup(self):
        settings = (L / 'LauncherWidgetSettings.kt').read_text()
        self.assertIn('HomeWidget.values().toList()', settings)
        self.assertIn('.putString("widget", config.widget.id)', settings)
        self.assertIn('sem carregar rotas na HOME', settings)
        self.assertIn('HomeWidget.values().any { it.id == value }', (L / 'LauncherBackup.kt').read_text())

    def test_mirrors(self):
        for name in ('LauncherWidgetPolicy.kt', 'LauncherWidgetStrip.kt', 'LauncherWidgetSettings.kt'):
            self.assertEqual((L / name).read_bytes(), (A / name).read_bytes())
