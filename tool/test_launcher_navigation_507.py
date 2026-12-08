"""Static integration guards for shared navigation; widget behavior is tested in Flutter."""
from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
def read(name): return (ROOT/name).read_text()
class Navigation507(unittest.TestCase):
    def test_observer_tracks_lifecycle(self):
        source = read('lib/app/launcher_module_navigation.dart')
        for marker in ('didPush', 'didPop', 'didRemove', 'didReplace', 'route.isActive', 'ModuleRoutePresence.covered'):
            self.assertIn(marker, source)
        self.assertNotIn('Navigator.of(', source)
    def test_guard_before_push(self):
        source = read('lib/app/app.dart').split('Future<void> _checkModuleRequest() async {')[1].split('Future<void> _acknowledgeModule')[0]
        self.assertLess(source.index('_moduleNavigation.presence(name)'), source.index('navigator.push<void>(route)'))
        self.assertIn('ModuleRoutePresence.covered', source)
        self.assertNotIn('popUntil', source)
        self.assertNotIn('pushAndRemoveUntil', source)
        self.assertNotIn('_moduleRoute', source)
    def test_shared_entry_points(self):
        for path in ('lib/screens/home_screen_redesign.dart', 'lib/screens/settings_screen.dart', 'lib/screens/map_workspace_shell.dart', 'lib/widgets/main_navigation_routes.dart', 'lib/screens/app_info_screen_components.dart', 'lib/screens/monitor_connect_screen.dart'):
            self.assertIn('sharedScreenRoute(', read(path), path)
        self.assertIn("launcherModuleRouteName('trips')", read('lib/screens/map_monitoring_screen.dart'))
        self.assertIn("launcherModuleRouteName('maps')", read('lib/screens/trip_planning_screen.dart'))
    def test_existing_native_bridge_untouched(self):
        self.assertIn('LauncherModuleRequest.peek', read('tool/android/MainActivity.kt'))
        self.assertIn('DiagnosticRouteObserver.instance, _moduleNavigation', read('lib/app/app.dart'))
