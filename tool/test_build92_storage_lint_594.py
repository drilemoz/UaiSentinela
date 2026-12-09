"""Regression contract for the analyzer failure in build 92."""
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

class StorageLint594(unittest.TestCase):
    def test_failure_guard_has_braces(self):
        source = (ROOT / 'lib/screens/storage_backup_screen.dart').read_text()
        self.assertRegex(source, r'if\s*\(_loadFailed\)\s*\{\s*return Scaffold\(')
        self.assertRegex(source, r'Tentar novamente[\s\S]*?\);\s*\}\s*if\s*\(_profile == null')
        self.assertNotRegex(source, r'if\s*\(_loadFailed\)\s*return')

    def test_ci_stays_strict(self):
        workflow = (ROOT / '.github/workflows/android-apk.yml').read_text()
        self.assertIn('flutter analyze --fatal-infos --fatal-warnings', workflow)

if __name__ == '__main__':
    unittest.main()
