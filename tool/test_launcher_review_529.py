import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Review529(unittest.TestCase):
    def test_single_weather_snapshot_per_publication(self):
        a=(L/'LauncherActivity.kt').read_text(); w=(L/'LauncherWeatherCache.kt').read_text()
        for token in ('weatherCache.readLabel(cached), cached, sync', 'weatherCache.readLabel(updated), updated, sync', 'if (!includeSync && clockDialog != null) handler.post(weatherTick)'):
            self.assertIn(token,a)
        self.assertIn('LauncherWeatherPolicy.usable(snapshot.updated, System.currentTimeMillis())',w)
        self.assertIn('LauncherWeatherPolicy.usable(updated, now)',w)
    def test_animation_opt_out(self):
        a=(L/'LauncherClockDialog.kt').read_text()
        self.assertIn('ValueAnimator.areAnimatorsEnabled()',a)
        self.assertIn('setDuration(150L)',a)
    def test_vacant_tiles(self):
        a=(L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherAppsAdapter.kt').read_text()
        self.assertIn('setSelector(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))',a)
        self.assertIn('if (!organizing) { tile.background = null; tile.tag = null }',a)
        self.assertIn('LauncherPressedState.clear(grid)',a)
        self.assertIn('view.isPressed = false',(L/'LauncherPressedState.kt').read_text())
    def test_all_native_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
