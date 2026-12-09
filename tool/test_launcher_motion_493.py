import unittest
from pathlib import Path
L=Path(__file__).resolve().parents[1]/'tool/android/launcher_home'
class DrawerMotion493(unittest.TestCase):
    def test_transitions_and_backup(self):
        self.assertIn('listOf("none", "fade", "slide", "zoom")',(L/'LauncherGridPolicy.kt').read_text())
        self.assertIn('listOf("Sem animação", "Desvanecer", "Deslizar", "Zoom suave")',(L/'LauncherAppearanceDialog.kt').read_text())
        self.assertIn('"drawerTransition" -> value in LauncherGridPolicy.transitions',(L/'LauncherBackupPolicy.kt').read_text())
    def test_interruption_and_lifecycle(self):
        s=(L/'LauncherActivity.kt').read_text() + (L/'LauncherGridMotion.kt').read_text()
        for token in ('ValueAnimator.areAnimatorsEnabled()', 'localDrag == null && !organizing', '(drawer || !externalWidget.hasVisibleWidgets())', 'grid.translationY = 0f', 'grid.scaleX = 1f', 'grid.scaleY = 1f', 'override fun onPause() {\n        resetDrawerMotion()', 'override fun onDestroy() {\n        resetDrawerMotion()', 'ViewCompat.requestApplyInsets(root)\n        resetDrawerMotion()', 'event.actionMasked == MotionEvent.ACTION_DOWN && localDrag == null) resetDrawerMotion()'):
            self.assertIn(token,s)
    def test_no_delayed_state_commit(self):
        s=(L/'LauncherActivity.kt').read_text()
        show=s.split('private fun showDrawer(open: Boolean)')[1].split('private fun setDrawerSearch')[0]
        self.assertLess(show.index('drawer = open'),show.index('renderMode()'))
        self.assertLess(show.index('renderMode()'),show.index('animateDrawerContent()'))
        motion=s.split('private fun animateDrawerContent')[1].split('private var loaded')[0]
        self.assertNotIn('postDelayed',motion)
        self.assertNotIn('withEndAction',motion)
