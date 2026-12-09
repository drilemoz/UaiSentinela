"""Ownership and integration contracts; Android dispatch still needs device validation."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]; L=R/'tool/android/launcher_home'
class Controllers553(unittest.TestCase):
    def setUp(self):
        self.a=(L/'LauncherActivity.kt').read_text()
        self.d=(L/'LauncherDragController.kt').read_text()
        self.t=(L/'LauncherTouchController.kt').read_text()
        self.s=(L/'LauncherSwipeTracker.kt').read_text()
    def test_drag_session_and_transport_owner(self):
        self.assertNotIn('data class LocalDrag',self.a)
        self.assertIn('get() = dragController.current',self.a)
        self.assertIn('set(value) { dragController.current = value }',self.a)
        self.assertIn('get() = dragController.folderHover',self.a)
        self.assertEqual(self.a.count('dragController.startTransport(drag, tile)'),2)
        self.assertIn('drag.source.startDragAndDrop(ClipData.newPlainText("Uai Sentinela", ""), View.DragShadowBuilder(tile), drag, 0)',self.d)
        self.assertIn('drag.source.cancelDragAndDrop()',self.d)
        self.assertNotIn('DRAG_FLAG_GLOBAL',self.d)
    def test_drop_target_resolution(self):
        self.assertIn('dragController.workspaceDropPosition(grid, adapter, x, y)',self.a)
        self.assertIn('dragController.folderTarget(drag, point, grid, adapter, folders)',self.a)
        for token in ('adapter.logicalPosition(exact)','LauncherCellPolicy.nearestCell','adapter.boundFolder','component == drag.component'):
            self.assertIn(token,self.d)
        for token in ('favorites.placeAt','folders.createOnWorkspace','folders.addFromWorkspace','dock.place'):
            self.assertNotIn(token,self.d)
    def test_touch_lifecycle(self):
        self.assertIn('touchController.dispatch(event, ::routeTouchEvent, ::finishPhysicalTouch)',self.a)
        self.assertIn('finally {',self.t)
        self.assertIn('clearIcon(); surface = null',self.t)
        self.assertIn('finishTraceTouch(TraceEvent.INTERRUPTED)',self.t)
        self.assertNotIn('launchApp(',self.t)
        self.assertNotIn('startActivity(',self.t)
    def test_swipe_tracker_is_pure(self):
        self.assertNotIn('import android.',self.s)
        self.assertIn('touchController.swipe.directionFor',(L/'LauncherSwipeRouter.kt').read_text())
        self.assertIn('if (released) start = null',self.s)
        self.assertIn('?.also { start = null }',self.s)
    def test_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
