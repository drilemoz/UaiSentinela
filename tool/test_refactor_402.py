"""Structural checks for the 402 parts and defensive battery handling."""
from pathlib import Path
import unittest
try:
    from tool.refactor_source_view import read_source
except ModuleNotFoundError:
    from refactor_source_view import read_source

ROOT = Path(__file__).resolve().parents[1]

class Refactor402(unittest.TestCase):
    def test_parts_registered_and_restored(self):
        groups = {
            'lib/screens/map_monitoring_screen.dart': {
                'map_monitoring_screen_poi_widgets.dart': '_matchesPoiFilter(',
                'map_monitoring_screen_appearance_widgets.dart': '_onlineMapLayerSpec {',
                'map_monitoring_screen_camera_sources_widgets.dart': '_cameraPreviewBuilderFor(',
            },
            'lib/widgets/offline_map_manager_sheet.dart': {
                'offline_map_manager_planning.dart': '_maxRadiusForZoom(',
            },
        }
        for path, parts in groups.items():
            parent = ROOT / path
            physical = parent.read_text()
            logical = read_source(parent)
            for name, method in parts.items():
                part = (parent.parent / name).read_text()
                self.assertTrue(part.startswith(f"part of '{parent.name}';"))
                self.assertEqual(physical.count(f"part '{name}';"), 1)
                self.assertEqual(physical.count(f'// refactor-part: {name}'), 1)
                self.assertIn(method, part)
                self.assertIn('\n'.join(part.splitlines()[3:-1]), logical)
                self.assertNotIn('setState(', part)
                self.assertNotIn('super.', part)

    def test_invalid_window_invalidates_cached_mean(self):
        path = 'meucelular/BatteryCurrentMath.kt'
        src = (ROOT / 'tool/android' / path).read_text()
        self.assertEqual(src, (ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela' / path).read_text())
        self.assertIn('lastValue = null\n        windowMs = null\n        if (points.size < 3)', src)
        self.assertIn('check(invalidated.observe(500000, 2, 100000) == null)', (ROOT / 'tool/kotlin/MeuCelularMathTest.kt').read_text())

    def test_timestamp_guard(self):
        src = (ROOT / 'lib/modules/meu_celular/battery_snapshot.dart').read_text()
        self.assertLess(src.index('value > 8640000000000000'), src.index('DateTime.fromMillisecondsSinceEpoch'))
        self.assertIn('value != value.roundToDouble()', src)
