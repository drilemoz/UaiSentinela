"""Native grid hit regression contracts; JVM API doubles in kotlin_tests/grid_hit_591."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R / 'tool/android/launcher_home'
class GridHit591(unittest.TestCase):
    def test_native_hit_then_strict_fallback(self):
        h = (L/'LauncherGridHit.kt').read_text()
        self.assertLess(h.index('grid.pointToPosition'), h.index('for (index in grid.childCount'))
        self.assertIn('if (!point.hits(grid)) return null', h)
        self.assertIn('return boundAppAt(grid, tile, position, appAt)?.let { it to tile }', h)
    def test_identity_binding_and_native_position(self):
        h = (L/'LauncherGridHit.kt').read_text(); a = (L/'LauncherAppsAdapter.kt').read_text()
        for marker in ('boundTile.boundPosition != position', 'grid.getChildAt(index) !== tile', 'it.component == bound'):
            self.assertIn(marker, h)
        self.assertIn('tile.boundPosition = position', a)
        self.assertIn('bound.boundPosition != position', a)
    def test_callbacks_and_rejections(self):
        a = (L/'LauncherActivity.kt').read_text(); h = (L/'LauncherInteractionTrace.kt').read_text()
        self.assertEqual(a.count('LauncherGridHit.boundAppAt(grid, tile, position, this@LauncherActivity.adapter::getItem)'), 2)
        for marker in ('GRID_LONG_APP','GRID_LONG_FOLDER','GRID_LONG_EMPTY','GRID_LONG_UNBOUND','PRESS_TARGET_LOST','PRESS_DIRECT_MENU'):
            self.assertIn('TraceEvent.'+marker, a); self.assertIn(marker, h)
        self.assertIn('if (emptyCell && appearance.desktop && !drawer && !organizing) showDesktopActions()', a)
    def test_mirrors(self):
        for name in ('LauncherGridHit.kt','LauncherAppsAdapter.kt','LauncherActivity.kt','LauncherInteractionTrace.kt'):
            self.assertEqual((L/name).read_bytes(), (R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/name).read_bytes())
