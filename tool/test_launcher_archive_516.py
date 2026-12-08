"""Static integration checks; no device/network access."""
from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
L = ROOT / 'tool/android/launcher_home'
A = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Archive516(unittest.TestCase):
    def test_passive_widgets(self):
        policy = (L/'LauncherWidgetPolicy.kt').read_text()
        strip = (L/'LauncherWidgetStrip.kt').read_text()
        for module in ('HISTORY', 'GALLERY', 'STATISTICS'):
            self.assertIn(f'{module}(LauncherModule.{module}.id, LauncherModule.{module}.label)', policy)
            self.assertIn(f'onModule(LauncherModule.{module})', strip)
            self.assertIn(f'{module}("module_{module.lower()}", LauncherModule.{module}.label, LauncherModule.{module})', policy)
        self.assertIn('HomeWidget.HISTORY, HomeWidget.GALLERY, HomeWidget.STATISTICS -> null', strip)
        self.assertIn('MAX_SHORTCUTS = 4', policy)
        for marker in ('startService(', 'postDelayed(', 'HttpURLConnection', 'CameraManager', 'requestPermissions('):
            self.assertNotIn(marker, strip)
    def test_named_routes(self):
        routes = (ROOT/'lib/app/launcher_module_routes.dart').read_text()
        for name, screen, args in [('history','EventsScreen',''), ('gallery','RemoteGalleryScreen','autoConnect: false'), ('statistics','StatisticsScreen','')]:
            self.assertIn(f"'{name}' => const {screen}({args})", routes)
            self.assertIn(f"{screen}() => '{name}'", routes)
    def test_gallery_waits_for_selection_from_launcher(self):
        source = (ROOT/'lib/screens/remote_gallery_screen.dart').read_text()
        self.assertIn('this.autoConnect = true', source)
        self.assertIn('if (widget.autoConnect && devices.length == 1)', source)
        self.assertIn('if (!mounted || _loading || _transferring) return;', source)
        self.assertIn('_client?.close();', source)
    def test_statistics_retry(self):
        source = (ROOT/'lib/screens/statistics_screen.dart').read_text()
        self.assertIn('EventHistoryService.instance', source)
        self.assertIn('_statistics.calculate(_history.events, period: _period)', source)
        self.assertIn('_loadFailed = true;', source)
        self.assertIn('Tentar novamente', source)
        self.assertIn('unawaited(_load());', source)
    def test_mirrors(self):
        for name in ('LauncherModuleRequest.kt','LauncherApps.kt','LauncherWidgetPolicy.kt','LauncherWidgetStrip.kt','LauncherWidgetSettings.kt'):
            self.assertEqual((A/name).read_bytes(), (L/name).read_bytes())
