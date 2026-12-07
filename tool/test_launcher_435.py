"""Static contracts for direct HOME dragging; touch dispatch requires Android."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher435(unittest.TestCase):
    def setUp(self):
        self.s=(L/'LauncherActivity.kt').read_text()
    def test_direct_long_press(self):
        for marker in ['beginDirectWorkspaceDrag(tile, it)', 'directPage = favorites.page()', 'gestureStart = null', 'root.startDragAndDrop', 'View.DragShadowBuilder(tile), drag, 0', 'isTouchExplorationEnabled != true']:
            self.assertIn(marker,self.s)
    def test_scope_and_cancel(self):
        for marker in ['area != Area.FAVORITES || organizing || drag.directPage != favorites.page()', 'localDrag?.directPage != null -> cancelOrganizationDrag()', 'if (open && localDrag?.directPage != null) cancelOrganizationDrag()']:
            self.assertIn(marker,self.s)
    def test_drop_and_deferred_refresh(self):
        for marker in ['position !in slots.indices', 'slots[position] == drag.component', 'drag.openActions = true', 'drag.changed = favorites.placeAt(drag.component, position)', 'finishDirectWorkspaceDrag(drag, event.result)', 'if (workspaceRefreshPending) filterApps()']:
            self.assertIn(marker,self.s)
    def test_gap_hit(self):
        for marker in ['grid.firstVisiblePosition + index','LauncherCellPolicy.nearestCell(bounds, x, y, grid.horizontalSpacing, grid.verticalSpacing)', 'x < grid.paddingLeft']:
            self.assertIn(marker,self.s)
    def test_spacing_and_existing_slots(self):
        self.assertIn('grid.verticalSpacing = dp(if (drawer || compact || appearance.desktop) 4 else 8)',self.s)
        self.assertIn('tile.setPadding(dp(4), verticalPad, dp(4), verticalPad)',self.s)
        self.assertIn('MAX_FAVORITES = 24',(L/'LauncherFavorites.kt').read_text())
    def test_mirror(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
