from pathlib import Path
import tempfile
import unittest

from tool.check_legacy_identity import ALLOWED, LEGACY_NAMES, SCOPE, allowed, violations


class LauncherIdentity461(unittest.TestCase):
    def test_exact_protocol_exceptions(self):
        for path, line in ALLOWED.items():
            self.assertTrue(allowed(path, line, LEGACY_NAMES[-1]))
            self.assertFalse(allowed(path, line + ' // extra', LEGACY_NAMES[-1]))
            self.assertFalse(allowed('lib/other.dart', line, LEGACY_NAMES[-1]))
            for name in LEGACY_NAMES[:-1]:
                self.assertFalse(allowed(path, line, name))

    def test_scans_other_lines_and_paths(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            for name in SCOPE:
                p = root / name
                if p.suffix:
                    p.touch()
                else:
                    p.mkdir()
            for path, line in ALLOWED.items():
                target = root / path
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(line + '\n', encoding='utf-8')
            self.assertEqual(violations(root), [])
            target = root / 'lib' / 'unexpected.dart'
            target.write_text('\n'.join(LEGACY_NAMES), encoding='utf-8')
            self.assertEqual({name for _, _, name in violations(root)}, set(LEGACY_NAMES))
            target.unlink()
            path = next(iter(ALLOWED))
            with (root / path).open('a', encoding='utf-8') as file:
                file.write(LEGACY_NAMES[-1] + '\n')
            self.assertEqual(violations(root), [(path, '2', LEGACY_NAMES[-1])])

    def test_real_project(self):
        self.assertEqual(violations(), [])
