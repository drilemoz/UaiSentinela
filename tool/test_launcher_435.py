"""Static contracts for direct HOME dragging; touch dispatch requires Android."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher435(unittest.TestCase):
    def setUp(self):
        self.s=(L/'LauncherActivity.kt').read_text()
    def test_direct_long_press(self):
        for marker in ['beginDirectWorkspaceDrag(tile, it)', 'directPage = favorites.page()', 'gestureStart = null', 'dragController.startTransport(drag, tile)', 'isTouchExplorationEnabled != true']:
            self.assertIn(marker,self.s)
    def test_scope_and_cancel(self):
        for marker in ['drawer || organizing || drag.directPage != favorites.page()', 'localDrag?.directPage != null -> cancelOrganizationDrag()', 'if (open && localDrag?.directPage != null) cancelOrganizationDrag()']:
            self.assertIn(marker,self.s)
    def test_drop_and_deferred_refresh(self):
        for marker in ['LauncherDropPolicy.validCell(favorites.slots(), drag.component, position)', 'favorites.placeAt(drag.component, position)', 'drag.changed = accepted', 'finishDirectWorkspaceDrag(drag, event.result)', 'if (workspaceRefreshPending) filterApps()']:
            self.assertIn(marker,self.s)
    def test_gap_hit(self):
        for marker in ['grid.firstVisiblePosition + index','LauncherCellPolicy.nearestCell(bounds, x, y, grid.horizontalSpacing, grid.verticalSpacing)', 'x < grid.paddingLeft']:
            self.assertIn(marker,(L/'LauncherDragController.kt').read_text())
    def test_spacing_and_existing_slots(self):
        self.assertIn('grid.verticalSpacing = gridGap(true)',self.s)
        self.assertIn('tile.setPadding(dp(4), verticalPad, dp(4), verticalPad)',(L/'LauncherAppsAdapter.kt').read_text())
        self.assertIn('MAX_FAVORITES = 24',(L/'LauncherFavorites.kt').read_text())
    def test_mirror(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
