import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]; L=R/'tool/android/launcher_home'
class Grid451(unittest.TestCase):
    def test_three_modes_and_paging(self):
        s=(L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherAppsAdapter.kt').read_text() + '\n' + (L/'LauncherDragController.kt').read_text() + (L/'LauncherDrawerController.kt').read_text() + (L/'LauncherSwipeRouter.kt').read_text()
        for marker in ['horizontalDrawer()', 'listDrawer()', 'LauncherDrawerPolicy.page(filtered, pageIndex, drawerPageSize)', 'drawerPage = position / drawerPageSize', 'LinearLayout.HORIZONTAL else LinearLayout.VERTICAL', 'HomeDirection.LEFT -> HomeAction.NEXT']:
            self.assertIn(marker,s)
    def test_bottom_slots_and_drop(self):
        s=(L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherAppsAdapter.kt').read_text() + '\n' + (L/'LauncherDragController.kt').read_text()
        for marker in ['grid.setStackFromBottom(appearance.desktop && !drawer)','LauncherGridPolicy.logical(position, cells.size, columns())', 'favorites.placeAt(drag.component, workspaceDropPosition', 'adapter.logicalPosition(exact)', 'selectGridStart()']:
            self.assertIn(marker,s)
    def test_persistence_and_backup(self):
        for key in ['drawerMode','drawerIconSize','homeRows','drawerRows','iconPack']:
            self.assertIn('"'+key+'"',(L/'LauncherAppearance.kt').read_text())
            self.assertIn('"'+key+'"',(L/'LauncherBackupPolicy.kt').read_text())
    def test_icon_pack_fallback(self):
        s=(L/'LauncherIconPack.kt').read_text()
        self.assertIn('getResourcesForApplication',s)
        self.assertIn('appfilter.xml',s)
        self.assertIn('pack?.drawable(component, side) ?: original(component)',(L/'LauncherIcons.kt').read_text())
        self.assertIn('com.novalauncher.THEME',(R/'tool/AndroidManifest.xml').read_text())
