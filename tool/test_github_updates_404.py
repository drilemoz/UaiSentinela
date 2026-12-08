"""Structural contracts for ABI-aware updates; runtime cases in Flutter tests."""
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def read(path):
    return (ROOT / path).read_text('utf8')


class GitHubUpdater404(unittest.TestCase):
    def test_android_order_is_wired_to_policy(self):
        native = read('tool/android/UaiSentinelaUpdateInstaller.kt')
        self.assertIn('"supportedAbis" -> result.success(Build.SUPPORTED_ABIS.toList())', native)
        self.assertEqual(native, read('android/app/src/main/kotlin/alsistemas/uaisentinela/UaiSentinelaUpdateInstaller.kt'))
        service = read('lib/services/github_release_update_service.dart')
        self.assertIn("invokeListMethod<String>('supportedAbis')", service)
        self.assertIn('supportedAbis: await _readSupportedAbis()', service)
        self.assertIn("...supportedAbis.where(supportedReleaseAbis.contains),\n      'universal',", service)
        self.assertIn("'UaiSentinela-v$version+$build-$abi.apk'", service)

    def test_verifiable_fallback_and_stale_release_guard(self):
        service = read('lib/services/github_release_update_service.dart')
        self.assertIn('if (downloadUrl == null || candidateDigest != null)', service)
        self.assertIn('if (digest != null) break;', service)
        self.assertIn('!identical(latest, release)', service)
        self.assertIn('status != UaiSentinelaUpdateStatus.available', service)
        native = read('tool/android/UaiSentinelaUpdateInstaller.kt')
        self.assertIn('actual != sha256', native)
        self.assertIn('readBytes != expectedSize', native)

    def test_selected_architecture_and_size_in_ui(self):
        ui = read('lib/screens/github_updates_screen.dart')
        self.assertIn('${release.architectureLabel} · ${_size(release.size)}', ui)
        self.assertIn('${release.architectureLabel} (${_size(release.size)})', ui)
        self.assertNotIn('O APK universal será baixado', ui)

    def test_flutter_regression_cases_present(self):
        tests = read('test/github_release_update_test.dart')
        for token in ('ARM64 tem prioridade', 'ARM32 nunca', 'x86_64 usa',
                      'segunda ABI compatível', 'digest inválido',
                      'ABI desconhecida', 'URL inválida', 'nenhum ativo compatível',
                      'release mais nova sem APK compatível'):
            self.assertIn(token, tests)


if __name__ == '__main__':
    unittest.main()
