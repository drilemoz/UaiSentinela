"""Contratos da integração do atualizador; não substituem testes no Android."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R / 'tool/android/launcher_home'

def read(path): return (R/path).read_text()

class Launcher442(unittest.TestCase):
    def test_manual_entrypoints_single_screen(self):
        activity = (L/'LauncherActivity.kt').read_text()
        self.assertIn('6 -> openModule(LauncherModule.UPDATES)', activity)
        self.assertIn('{ openModule(LauncherModule.UPDATES) }', activity)
        self.assertIn('is ModuleEntry.Flutter -> openModule(entry.module, origin)', activity)
        self.assertNotIn('updates.show()', activity)
        self.assertNotIn('Atualizações locais (HOME)', activity)
        self.assertIn('HomeShortcut.UPDATES -> onUpdates()', (L/'LauncherWidgetStrip.kt').read_text())
        self.assertIn('SharedModule.updates => const GitHubUpdatesScreen()', read('lib/app/shared_module_screens.dart'))

    def test_query_shared(self):
        client = (L/'LauncherUpdateClient.kt').read_text()
        installer = read('tool/android/UaiSentinelaUpdateInstaller.kt')
        service = read('lib/services/github_release_update_service.dart')
        self.assertIn('SharedReleaseQuery(SystemClock::elapsedRealtime, ::fetchReleaseBody)', client)
        self.assertIn('select(JSONArray(releases()), installed, abis)', client)
        self.assertIn('result.success(LauncherUpdateClient.releases(force))', installer)
        self.assertIn('releaseWorker.execute', installer)
        self.assertIn("invokeMethod<String>('releaseBody', {'force': force})", service)
        self.assertNotIn("Uri.https('api.github.com'", service)
        self.assertIn('await check(force: false)', service)
        self.assertIn('_updates.check(force: false)', read('lib/screens/github_updates_screen.dart'))
        self.assertIn('() => unawaited(_updates.check())', read('lib/screens/github_updates_screen.dart'))

    def test_automatic_home_never_launches_or_installs(self):
        s = (L/'LauncherUpdateCenter.kt').read_text()
        for marker in ('LauncherUpdateClient.check', 'if (foreground && release != null', 'worker.execute', '60_000L'):
            self.assertIn(marker, s)
        for marker in ('startActivity', 'LauncherUpdateClient.download', 'verifyLauncher', 'openInstaller', 'FlutterEngine'):
            self.assertNotIn(marker, s)

    def test_bounded_cache_and_mirror(self):
        s = (L/'SharedReleaseQuery.kt').read_text()
        for marker in ('@Synchronized', 'age < 60_000L', 'requestedAt <= completed', 'cached = result'):
            self.assertIn(marker, s)
        for file in ['SharedReleaseQuery.kt','LauncherUpdateCenter.kt','LauncherUpdateClient.kt','LauncherActivity.kt']:
            self.assertEqual((L/file).read_bytes(), (R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/file).read_bytes())
