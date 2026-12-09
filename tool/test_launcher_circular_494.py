import unittest
from pathlib import Path
L=Path(__file__).resolve().parents[1]/'tool/android/launcher_home'
class Circular494(unittest.TestCase):
    def test_preferences(self):
        a=(L/'LauncherAppearance.kt').read_text(); d=(L/'LauncherAppearanceDialog.kt').read_text(); s=(L/'LauncherAppearanceScope.kt').read_text(); b=(L/'LauncherBackupPolicy.kt').read_text()
        for k in ('drawerLoop','homeTransition'):
            self.assertIn('"'+k+'"',a); self.assertIn('"'+k+'"',b); self.assertIn(k+' = defaults.'+k,s)
        self.assertIn('drawerLoop = loop.isChecked',d); self.assertIn('homeTransition = LauncherGridPolicy.transitions',d)
    def test_horizontal(self):
        s=((L/'LauncherActivity.kt').read_text() + (L/'LauncherHomePages.kt').read_text()); step=s.split('private fun stepPage')[1].split('private fun installPageGesture')[0]
        self.assertIn('LauncherGridPolicy.drawerStep',step); self.assertIn('appearance.drawerLoop',step)
        self.assertIn('if (drawer) {\n            pageBar.visibility = View.GONE',s)
        self.assertIn('LauncherGridPolicy.pageCount(adapter.drawerResults.size, drawerPageSize), delta, appearance.drawerLoop',step)
        self.assertIn('animatePageContent(appearance.homeTransition, delta)',step)
    def test_vertical_and_motion_guards(self):
        s=((L/'LauncherActivity.kt').read_text() + (L/'LauncherHomePages.kt').read_text()); g=s.split('override fun dispatchTouchEvent')[1].split('private fun installDrawerGesture')[0]
        g += (L/'LauncherSwipeRouter.kt').read_text()
        self.assertIn('verticalLoopEdge = if (::grid.isInitialized && drawer && !horizontalDrawer())',g)
        self.assertIn('LauncherGridPolicy.verticalLoopTarget',g); self.assertIn('grid().setSelection(target)',g)
        self.assertIn('gestureConsumed = true',g); self.assertIn('grid.translationX = 0f',(L/'LauncherGridMotion.kt').read_text())
        m=s.split('private fun animatePageContent')[1].split('private var loaded')[0]
        for v in ('ValueAnimator.areAnimatorsEnabled()', 'localDrag == null', '!externalWidget.hasVisibleWidgets()', 'LauncherGridMotion.page'):
            self.assertIn(v,m)
