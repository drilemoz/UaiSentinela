"""Structural regression contracts; Flutter runtime validation remains separate."""
from pathlib import Path
import re
import unittest
try:
    from tool.refactor_source_view import read_source
except ModuleNotFoundError:
    from refactor_source_view import read_source

ROOT = Path(__file__).resolve().parents[1]
SCREENS = ROOT / 'lib/screens'

class Refactor400(unittest.TestCase):
    def test_parts_registered_and_no_protected_state_mutations(self):
        parts = {
            'map_monitoring_screen.dart': {
                'map_monitoring_screen_google_widgets.dart': ['_googleMarkers', '_googleSimpleMarker', '_googlePolylines'],
                'map_monitoring_screen_fullscreen_widgets.dart': ['_buildFullscreenCamera'],
            },
            'trip_planning_screen.dart': {
                'trip_planning_preview_coverage.dart': ['_previewCoverageMessage', '_offlinePoisOnRoute', '_nearbyRoutePlaces'],
                'trip_planning_preview_map.dart': ['_routeMap'],
            },
        }
        for parent, names in parts.items():
            physical = (SCREENS / parent).read_text()
            logical = read_source(SCREENS / parent)
            for name, methods in names.items():
                part = (SCREENS / name).read_text()
                self.assertEqual(physical.count(f"part '{name}';"), 1)
                self.assertEqual(physical.count(f'// refactor-part: {name}'), 1)
                self.assertTrue(part.startswith(f"part of '{parent}';"))
                self.assertNotIn('setState(', part)
                self.assertNotIn('super.', part)
                for method in methods:
                    pattern = rf'(?m)^  [A-Za-z][^\n]+ {method}\('
                    self.assertRegex(part, pattern)
                    self.assertEqual(len(re.findall(pattern, logical)), 1)
                    self.assertEqual(len(re.findall(pattern, physical)), 0)

    def test_insufficient_geometry_precedes_camera_and_coverage(self):
        preview = (SCREENS / 'trip_planning_preview_map.dart').read_text()
        guard = preview.index('if (points.length < 2) {')
        self.assertLess(guard, preview.index('CameraFit.coordinates('))
        self.assertLess(guard, preview.index('points.first'))
        self.assertLess(guard, preview.index('points.last'))
        self.assertIn('Traçado insuficiente para exibir o mapa da rota.', preview)
        coverage = (SCREENS / 'trip_planning_preview_coverage.dart').read_text()
        self.assertLess(coverage.index('if (route.points.length < 2) {'), coverage.index('final package = _selectedPreviewMap;'))
        self.assertIn('Traçado insuficiente para verificar a cobertura do mapa.', coverage)

    def test_preview_remains_lazy_and_no_new_network(self):
        physical = (SCREENS / 'trip_planning_screen.dart').read_text()
        self.assertIn('if (_showRouteMap) _routeMap(trip)', physical)
        preview = (SCREENS / 'trip_planning_preview_map.dart').read_text()
        self.assertIn('if (_showOnlineBaseMap)', preview)
        self.assertIn('if (!_showOnlineBaseMap && provider != null)', preview)
        self.assertIn('ExpandableAttributionLayer(', preview)
        self.assertNotIn('http.get(', preview)
        self.assertNotIn('Geolocator.', preview)

if __name__ == '__main__':
    unittest.main()
