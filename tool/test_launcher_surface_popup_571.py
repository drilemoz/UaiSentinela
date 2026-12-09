import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class SurfacePopup571(unittest.TestCase):
    def test_dedicated_surface_delegation(self):
        a=(L/'LauncherActivity.kt').read_text(); g=(L/'LauncherSurfaceGestures.kt').read_text()
        self.assertIn('surfaceGestures.installPageGesture(view, ::stepPage)',a)
        self.assertIn('surfaceGestures.installDrawerGesture(view, { drawer }, ::showDrawer)',a)
        self.assertIn('val threshold = maxOf(dp(40), slop * 3)',g)
        self.assertIn('LauncherGesturePolicy.swipeThreshold(dp(48), dp(32), slop, elapsed)',g)
        self.assertEqual(g.count('target.performClick()'),2)
    def test_popup_owns_state(self):
        a=(L/'LauncherActivity.kt').read_text(); p=(L/'LauncherContextPopup.kt').read_text()
        for token in ('private var heldAppMenu','private var catalogAfterPopup'):
            self.assertNotIn(token,a); self.assertIn(token,p)
        self.assertIn('if (contextPopup.deferCatalog { publish() }) return',a)
        self.assertEqual(a.count('contextPopup.close()'),2)
        self.assertIn('if (appActionsPopup === popup) { appActionsPopup = null; releasePopup() }',p)
        self.assertIn('if (publish != null) handler.post { publish() }',p)
    def test_close_discards_deferred_catalog(self):
        p=(L/'LauncherContextPopup.kt').read_text().split('fun close()')[1].split('fun show(')[0]
        self.assertLess(p.index('catalogAfterPopup = null'),p.index('appActionsPopup?.dismiss()'))
