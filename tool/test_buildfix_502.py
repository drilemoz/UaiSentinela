import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

class Buildfix502(unittest.TestCase):
    def test_download_guard_has_braces(self):
        source = (ROOT / 'lib/services/github_release_update_service.dart').read_text(encoding='utf-8')
        self.assertRegex(source, r'!identical\(latest, release\)\)\s*\{\s*return;\s*\}')
        self.assertNotIn('!identical(latest, release)) return;', source)

if __name__ == '__main__':
    unittest.main()
