"""Regressão das atribuições obsoletas do flutter_map no build Android 1."""
import re
import unittest
from pathlib import Path

try:
    from tool.refactor_source_view import read_source
except ModuleNotFoundError:
    from refactor_source_view import read_source

ROOT = Path(__file__).resolve().parents[1]

class MapAttributionTest(unittest.TestCase):
    def test_attribution_uses_current_api(self):
        for name in ('offline_area_selection_screen.dart', 'trip_planning_screen.dart'):
            with self.subTest(name=name):
                source = read_source(ROOT / 'lib/screens' / name)
                self.assertNotIn('RichAttributionWidget', source)
                self.assertNotIn('TextSourceAttribution', source)
                self.assertIn('ExpandableAttributionLayer(', source)
                self.assertIn('expandedBuilder: (_) => const Text(', source)
                self.assertIn('© OpenStreetMap contributors', source)

    def test_dependency_and_strict_analyzer(self):
        pubspec = (ROOT / 'pubspec.yaml').read_text()
        version = re.search(r'(?m)^  flutter_map: \^?(\d+)\.(\d+)\.(\d+)', pubspec)
        self.assertIsNotNone(version)
        self.assertGreaterEqual(tuple(map(int, version.groups())), (8, 4, 0))
        workflow = (ROOT / '.github/workflows/android-apk.yml').read_text()
        self.assertIn('flutter analyze --fatal-infos --fatal-warnings', workflow)
