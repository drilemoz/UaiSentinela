from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
L = ROOT / 'tool/android/launcher_home'
A = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Cameras513(unittest.TestCase):
    def test_passive_entries(self):
        policy = (L/'LauncherWidgetPolicy.kt').read_text()
        strip = (L/'LauncherWidgetStrip.kt').read_text()
        for module in ('CAMERAS', 'MONITOR'):
            self.assertIn(f'{module}(LauncherModule.{module}.id, LauncherModule.{module}.label)', policy)
            self.assertIn(f'onModule(LauncherModule.{module})', strip)
        self.assertIn('MONITOR("module_monitor", LauncherModule.MONITOR.label, LauncherModule.MONITOR)', policy)
        self.assertIn('HomeWidget.CAMERAS, HomeWidget.MONITOR -> null', strip)
        for name in ('startService(', 'postDelayed(', 'HttpURLConnection', 'CameraManager', 'requestPermissions('):
            self.assertNotIn(name, strip)
    def test_shared_routes(self):
        routes = (ROOT/'lib/app/launcher_module_routes.dart').read_text()
        self.assertIn("'monitor' => const MonitorConnectScreen()", routes)
        self.assertIn("'cameras' => sharedModuleScreen(SharedModule.cameras)", routes)
        monitor = (ROOT/'lib/screens/monitor_connect_screen.dart').read_text()
        self.assertIn('analysisEnabled: _analyze', monitor)
        self.assertIn('onChanged: (value) => setState(() => _analyze = value)', monitor)
    def test_timer_disposal(self):
        camera = (ROOT/'lib/screens/multi_camera_screen.dart').read_text()
        self.assertIn('await _refreshStatuses();\n    if (!mounted) return;\n    _statusTimer?.cancel();\n    _statusTimer = Timer.periodic(', camera)
        self.assertIn('if (!mounted || _refreshing) return;', camera)
        self.assertIn('void dispose() {\n    _statusTimer?.cancel();', camera)
        resume = (ROOT/'lib/screens/multi_camera_screen_monitoring.dart').read_text()
        self.assertIn('if (!mounted) return;\n    _statusTimer?.cancel();\n    _statusTimer = Timer.periodic(', resume)
    def test_mirrors(self):
        for name in ('LauncherWidgetPolicy.kt','LauncherWidgetStrip.kt','LauncherWidgetSettings.kt'):
            self.assertEqual((L/name).read_bytes(),(A/name).read_bytes())
