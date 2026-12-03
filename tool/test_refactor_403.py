"""Structural regressions for planning parts and stale async results (not runtime tests)."""
from pathlib import Path
import unittest
try:
    from tool.refactor_source_view import read_source
except ModuleNotFoundError:
    from refactor_source_view import read_source

ROOT = Path(__file__).resolve().parents[1]
SCREENS = ROOT / 'lib/screens'


class Refactor403(unittest.TestCase):
    def test_parts_registered_and_restored(self):
        groups = {
            'trip_planning_screen.dart': {
                'trip_planning_weather_widgets.dart': '_weatherDayLine(',
                'trip_planning_stage_navigation.dart': '_stageSlides(',
                'trip_planning_day_widgets.dart': '_dayCard(',
                'trip_planning_offline_widgets.dart': '_offlineReadinessCard(',
            },
            'map_monitoring_screen.dart': {
                'map_monitoring_screen_location_widgets.dart': '_buildUnavailable(',
            },
        }
        for parent, parts in groups.items():
            path = SCREENS / parent
            physical = path.read_text()
            logical = read_source(path)
            for name, method in parts.items():
                part = (SCREENS / name).read_text()
                self.assertTrue(part.startswith(f"part of '{parent}';"))
                self.assertEqual(physical.count(f"part '{name}';"), 1)
                self.assertEqual(physical.count(f'// refactor-part: {name}'), 1)
                self.assertIn(method, part)
                self.assertIn('\n'.join(part.splitlines()[3:-1]), logical)
                self.assertNotIn('setState(', part)
                self.assertNotIn('super.', part)

    def test_async_results_require_original_draft(self):
        src = (SCREENS / 'trip_planning_screen.dart').read_text()
        cases = [
            ('_findStops(', 'final places = await', '!identical(_draft, draft)', '_draft = draft.copyWith'),
            ('_selectStartDate(', 'await showDatePicker(', '!identical(_draft, trip)', '_draft = trip.copyWith'),
            ('_checkTripWeather(', 'await const TripWeatherForecastService().fetch(', '!identical(_draft, trip)', '_draft = trip.copyWith'),
            ('_fillLocalPlaces(', 'final places = await', '!identical(_draft, trip)', '_draft = trip.copyWith'),
        ]
        for name, awaited, guard, assignment in cases:
            with self.subTest(method=name):
                start = src.index('  Future<void> ' + name)
                end = src.index('\n  }', start)
                method = src[start:end]
                self.assertLess(method.index(awaited), method.index(guard))
                self.assertLess(method.index(guard), method.index(assignment))
                self.assertIn('!mounted', method[method.index(awaited):method.index(guard)])
                self.assertIn('return;', method[method.index(guard):method.index(assignment)])
