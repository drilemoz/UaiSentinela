"""Contratos estáticos de drag-and-drop; instrumentação Android pendente."""
import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
NATIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher413(unittest.TestCase):
    def test_explicit_mode_and_accessible_menu(self):
        s = (NATIVE/'LauncherActivity.kt').read_text()
        for marker in ('button("Organizar")', '"Concluir"', 'if (organizing) showAppActions(app, tile)', 'if (organizing && !drawer && !appearance.desktop) beginOrganizationDrag', 'else showAppActions(it, tile)', 'if (open && organizing) setOrganizing(false)'):
            self.assertIn(marker,s)
    def test_local_and_validated(self):
        s = (NATIVE/'LauncherActivity.kt').read_text() + (NATIVE/'LauncherDragController.kt').read_text()
        for marker in ('drag, 0)', 'event.localState as? LocalDrag ?: return false', 'drag !== localDrag', 'drag.component !in appsByComponent', 'drag.component !in origin', 'ACTION_DRAG_ENDED', 'cancelDragAndDrop()', 'handler.post { if (active && !isDestroyed) filterApps() }'):
            self.assertIn(marker,s)
        self.assertNotIn('DRAG_FLAG_GLOBAL',s)
    def test_two_drop_targets(self):
        s = (NATIVE/'LauncherActivity.kt').read_text() + '\n' + (NATIVE/'LauncherDockRenderer.kt').read_text()
        for marker in ('grid.setOnDragListener', 'dockRow.setOnDragListener', 'grid.pointToPosition', 'tag = app.component', 'favorites.place(drag.component, anchor)', 'dock.place(drag.component, anchor)', 'area == Area.DOCK && !appearance.showDock'):
            self.assertIn(marker,s)
    def test_independent_persistence_and_bounds(self):
        for file,limit in [('LauncherFavorites.kt','MAX_FAVORITES'),('LauncherDock.kt','MAX_DOCK')]:
            s=(NATIVE/file).read_text()
            self.assertIn(f'LauncherOrder.place(components(), component, anchor, {limit}) ?: return false',s)
        s=(NATIVE/'LauncherOrder.kt').read_text()
        self.assertIn('old < 0 && values.size >= limit',s)
        self.assertIn('values.toMutableList()',s)
    def test_mirror(self):
        for f in NATIVE.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(ROOT/'tool/android/launcher_home'/f.name).read_bytes())
