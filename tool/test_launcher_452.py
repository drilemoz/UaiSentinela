import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R / 'tool/android/launcher_home'
class Appearance452(unittest.TestCase):
    def test_preferences_and_backup(self):
        for key in ['dockIconSize','homeGap','drawerGap','dockGap','homeLabelSize','drawerLabelSize','dockLabelSize','drawerTransition']:
            self.assertIn('"'+key+'"',(L/'LauncherAppearance.kt').read_text())
            self.assertIn('"'+key+'"',(L/'LauncherBackupPolicy.kt').read_text())
            self.assertIn(key+' = ',(L/'LauncherAppearanceDialog.kt').read_text())
    def test_grid_and_label_rendering(self):
        s=(L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherAppsAdapter.kt').read_text() + '\n' + (L/'LauncherDockRenderer.kt').read_text()
        for marker in ['grid.verticalSpacing = gridGap(true)','grid.horizontalSpacing = gridGap(false)','tileWidth(), gridGap(false)','val gap = gridGap(true)','caption.textSize = state.labelSize.toFloat()','labelMeasure.apply','appearance.dockLabelSize.toFloat()','LauncherGridPolicy.dockSize(appearance.dockIconSize, appearance.iconSize)','setPadding(dockPadding, dp(3), dockPadding, dp(3))']:
            self.assertIn(marker,s)
    def test_transition_opt_in_and_cleanup(self):
        s=(L/'LauncherActivity.kt').read_text() + (L/'LauncherGridMotion.kt').read_text()
        for marker in ['if (changed) animateDrawerContent()', 'LauncherGridPolicy.drawerMotion(appearance.drawerTransition', 'grid.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)', 'grid.animate().cancel()', 'override fun onPause() {\n        resetDrawerMotion()', 'override fun onDestroy() {\n        resetDrawerMotion()']:
            self.assertIn(marker,s)
    def test_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
