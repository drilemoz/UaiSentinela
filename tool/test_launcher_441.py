"""Static contracts for shared destinations; runtime test in test/launcher_module_routes_test.dart."""
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[1]

def read(path):
    return (ROOT / path).read_text(encoding='utf-8')

class Launcher441(unittest.TestCase):
    def test_shared_factory_and_routes(self):
        factory = read('lib/app/shared_module_screens.dart')
        routes = read('lib/app/launcher_module_routes.dart')
        pairs = dict(re.findall(r'SharedModule\.(\w+) => const (\w+)\(\)', factory))
        self.assertEqual(pairs, {'appearance':'AppearanceSettingsScreen','backup':'StorageBackupScreen','diagnostics':'ErrorCenterScreen','health':'SystemHealthScreen','cameras':'MultiCameraScreen','updates':'GitHubUpdatesScreen','device':'MeuCelularScreen'})
        for key in pairs:
            self.assertIn(f"'{key}' => sharedModuleScreen(SharedModule.{key})", routes)
        self.assertEqual(len(re.findall(r"'\w+' =>", routes)), 15)
        self.assertIn('_ => null', routes)
        self.assertNotIn('SettingsScreen()', factory.replace('AppearanceSettingsScreen()', ''))

    def test_existing_entrypoints_reuse_factory(self):
        settings = read('lib/screens/settings_screen.dart')
        for key in ('appearance','backup','diagnostics','health','cameras'):
            self.assertIn(f'sharedModuleScreen(SharedModule.{key})', settings)
        for path in ('lib/app/app.dart','lib/screens/app_info_screen_components.dart'):
            self.assertIn('sharedModuleScreen(SharedModule.updates)', read(path))

    def test_native_actions_remain_available(self):
        activity = read('tool/android/launcher_home/LauncherActivity.kt')
        for marker in ('NativeModule.ENERGY -> showEnergy()', '6 -> openModule(LauncherModule.UPDATES)', '19 -> openModule(LauncherModule.BACKUP)', '14 -> showHomeDiagnostics()', '10 -> syncCenter.show()', 'LauncherModuleCatalog.inGroup(group)', 'openCatalogEntry(entry)'):
            self.assertIn(marker, activity)
        self.assertIn('Backup e restauração geral', activity)
        self.assertIn('Energia rápida (HOME)', read('tool/android/launcher_home/LauncherModuleRequest.kt'))

    def test_gates_unchanged(self):
        app = read('lib/app/app.dart')
        for marker in ('onboardingCompleted()', 'AppLaunchMode.normal', 'TransmitterExclusivePolicy.enabled', 'AppLifecycleState.resumed', 'navigator.push<void>(route)'):
            self.assertIn(marker, app)
        request = read('tool/android/launcher_home/LauncherModuleRequest.kt')
        self.assertIn('TTL_MS = 120_000L', request)
        self.assertIn('pending = null', request)
        self.assertNotIn('getStringExtra', request)
