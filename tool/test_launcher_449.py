from pathlib import Path
import unittest
ROOT=Path(__file__).resolve().parents[1]
class Launcher449(unittest.TestCase):
    def test_battery_lint(self):
        source=(ROOT/'lib/modules/meu_celular/battery_watch_tile.dart').read_text()
        self.assertIn('if (mounted && !_busy) {\n        setState(() {',source)
        self.assertIn('flutter analyze --fatal-infos --fatal-warnings',(ROOT/'.github/workflows/android-apk.yml').read_text())
    def test_peek_after_preconditions(self):
        source=(ROOT/'lib/app/app.dart').read_text().split('Future<void> _checkModuleRequest() async {')[1].split('Future<void> _acknowledgeModule')[0]
        self.assertLess(source.index('onboardingCompleted()'),source.index("('peek')"))
        self.assertIn("('peek');\n      if (!mounted || WidgetsBinding.instance.lifecycleState != AppLifecycleState.resumed)",source)
        self.assertLess(source.index('navigator.push<void>(route)'),source.rindex("await _acknowledgeModule(token, 'pushed')"))
        self.assertNotIn("('take')",source)
    def test_receipt_native(self):
        source=(ROOT/'tool/android/launcher_home/LauncherModuleRequest.kt').read_text()
        self.assertIn('if (request.token != token) return false',source)
        self.assertIn('++sequence',source)
        self.assertIn('TTL_MS = 120_000L',source)
        self.assertEqual(source,(ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherModuleRequest.kt').read_text())
