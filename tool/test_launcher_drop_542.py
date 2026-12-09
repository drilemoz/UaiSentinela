import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]; L=R/'tool/android/launcher_home'
class Drop542(unittest.TestCase):
    def setUp(self): self.s=(L/'LauncherActivity.kt').read_text()
    def test_root_owns_direct_drag(self):
        self.assertIn('setOnDragListener { _, event -> onDrop(event) }',(L/'LauncherWindowLayout.kt').read_text())
        self.assertIn('::handleDirectDrop)',self.s)
        d=self.s.split('private fun handleDirectDrop')[1].split('private fun finishDrawerDrag')[0]
        for t in ('drag.directPage == null || drag !== localDrag','ACTION_DRAG_STARTED','ACTION_DRAG_ENDED','drag.component !in origin','LauncherDropGeometry.fromRoot','LauncherDropPolicy.dockIndex','LauncherDropPolicy.validCell','workspaceRefreshPending = true','finishDirectWorkspaceDrag(drag, event.result)'):
            self.assertIn(t,d)
        self.assertNotIn('filterApps()',d)
        for method in ('handleOrganizationDrop','handleFolderDrop'):
            self.assertIn('if (drag.directPage != null) return false',self.s.split('private fun '+method)[1].split('when (event.action)')[0])
    def test_dock_owned_tap_and_hold(self):
        for t in ('dockIconAt(x, y) ?: gridIconAt(x, y)','press.tile.parent === dockRow','resolved.area == Area.DOCK','beginDirectWorkspaceDrag(tile, it, Area.DOCK)','trace(TraceEvent.DOCK_CLICK, TraceSurface.DOCK)'):
            self.assertIn(t,self.s)
        dock=(L/'LauncherDockRenderer.kt').read_text()
        self.assertEqual(dock.count('if (!ownsStream())'),2)
        self.assertIn('tag = drawerTag',dock)
    def test_drag_diagnostics(self):
        history=(L/'LauncherInteractionTrace.kt').read_text()
        for t in ('DRAG_STARTED','DRAG_START_FAILED','DRAG_ACCEPTED','DRAG_REJECTED','DRAG_CANCELLED'):
            self.assertIn(t,history); self.assertIn('TraceEvent.'+t,self.s)
    def test_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
