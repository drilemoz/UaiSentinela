"""Structural contracts for the private parts and shared release history."""
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[1]
SCREENS = ROOT / 'lib/screens'


class Refactor398(unittest.TestCase):
    def test_parts_are_declared_and_link_back(self):
        for parent, pattern in (
            ('map_monitoring_screen.dart', 'map_monitoring_screen_*_widgets.dart'),
            ('app_info_screen.dart', 'app_info_history_*.dart'),
        ):
            source = (SCREENS / parent).read_text('utf-8')
            parts = list(SCREENS.glob(pattern))
            self.assertTrue(parts)
            for part in parts:
                self.assertIn(f"part '{part.name}';", source)
                self.assertTrue(part.read_text('utf-8').startswith(f"part of '{parent}';"))

    def test_history_card_refs_and_current_release(self):
        source = (SCREENS / 'app_info_screen_components.dart').read_text('utf-8')
        source += '\n'.join(p.read_text('utf-8') for p in SCREENS.glob('app_info_history_*.dart'))
        names = re.findall(r'(?m)^const (_(?:compactRelease|release)\d+) = _ReleaseCard\(', source)
        self.assertEqual(len(names), len(set(names)))
        version = re.search(r'(?m)^version: (\d+\.\d+\.(\d+))\+', (ROOT/'pubspec.yaml').read_text('utf-8'))
        current = '_release' + version.group(2)
        self.assertEqual(source.count('current: true,'), 1)
        self.assertIn(f"version: '{version.group(1)}',\n          current: true,", source)
        all_refs = []
        for list_name in ('_allReleaseCards', '_compactReleaseCards'):
            body = source.split(f'const {list_name} = <_ReleaseCard>[', 1)[1].split('];', 1)[0]
            refs = re.findall(r'(?m)^  (_\w+),$', body)
            self.assertEqual(refs[0], current)
            self.assertEqual(len(refs), len(set(refs)))
            self.assertTrue(set(refs) <= set(names))
            all_refs.extend(refs)
        self.assertEqual(set(all_refs), set(names))

    def test_no_identical_historical_card_copies(self):
        source = (SCREENS / 'app_info_screen_components.dart').read_text('utf-8')
        source += '\n'.join(p.read_text('utf-8') for p in SCREENS.glob('app_info_history_*.dart'))
        cards = re.findall(r'(?m)^const _(?:compactRelease|release)\d+ = (_ReleaseCard\(\n.*?\n        \));', source, re.S)
        self.assertGreater(len(cards), 350)
        self.assertEqual(len(cards), len(set(cards)))


if __name__ == '__main__':
    unittest.main()
