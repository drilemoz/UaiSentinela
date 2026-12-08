"""Regressão estática do lint do build 66; não substitui flutter analyze."""
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

class ClockBuild66(unittest.TestCase):
    def test_nullable_weather_condition(self):
        source = (ROOT / 'lib/screens/clock_dashboard_screen.dart').read_text()
        self.assertNotIn('if (condition != null) condition', source)
        self.assertIn("?condition].join(' · ')", source)
        self.assertIn('if (temp != null)', source)
        self.assertIn("current.isEmpty ? 'Condições atuais indisponíveis'", source)

    def test_strict_analyzer_remains(self):
        workflows = '\n'.join(p.read_text() for p in (ROOT / '.github/workflows').glob('*.y*ml'))
        self.assertIn('flutter analyze --fatal-infos --fatal-warnings', workflows)
