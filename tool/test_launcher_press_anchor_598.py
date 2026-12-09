import unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
L=ROOT/'tool/android/launcher_home'
class PressAnchor598(unittest.TestCase):
    def test_anchor_is_captured_and_revalidated(self):
        a=(L/'LauncherActivity.kt').read_text(); h=(L/'LauncherGridHit.kt').read_text()
        self.assertIn('val position: Int = (tile as? LauncherGridTile)?.boundPosition ?: -1',a)
        for m in ('bound.boundPosition == position','bound.boundComponent == component','bound.boundFolderId == null','appAt(position)?.component == component','grid.indexOfChild(tile) >= 0'):
            self.assertIn(m,h)
        resolver=h.split('fun resolvePress(')[1].split('fun find(')[0]
        self.assertNotIn('pointToPosition',resolver)
        self.assertIn('if (matched != null) return null',resolver)
    def test_coordinates_cannot_veto_valid_anchor(self):
        a=(L/'LauncherActivity.kt').read_text().split('private fun refreshAppPress(')[1].split('private fun cancelGridTouch')[0]
        self.assertLess(a.index('if (validAppPress(press))'),a.index('val hit = iconAt'))
        self.assertIn('TraceEvent.PRESS_ANCHOR_REUSED)\n            return press',a)
        self.assertIn('LauncherGridHit.resolvePress(grid, press.position, press.app.component',a)
        self.assertIn('takeIf(::validAppPress)',a)
    def test_release_keeps_movement_guard(self):
        r=(L/'LauncherPhysicalPressRouter.kt').read_text()
        self.assertIn('if (iconGesture.wasMoved) null else refreshAppPress',r)
        self.assertIn('iconGesture.release(',r)
        self.assertIn('iconGesture.interrupt(); cancelHold()',r)
    def test_pending_hold_revalidates_recreated_tile(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('original?.let { if (validAppPress(it)) it else refreshAppPress(it, it.x, it.y) }',a)
        self.assertIn('if (valid) pendingAppPress = press',a)
        self.assertIn('LauncherWorkspaceInteraction.pressDecision(valid',a)
    def test_mirrors(self):
        for name in ('LauncherActivity.kt','LauncherGridHit.kt','LauncherInteractionTrace.kt','LauncherPhysicalPressRouter.kt'):
            self.assertEqual((L/name).read_bytes(),(ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/name).read_bytes())
