import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Workspace484(unittest.TestCase):
    def test_menu_or_drag(self):
        a=(L/'LauncherActivity.kt').read_text()
        for marker in ('queueAppPress(tile, it)', 'LauncherWorkspaceInteraction.pressDecision(valid', 'Press.DRAG', 'Press.MENU', 'MotionEvent.ACTION_CANCEL', 'LauncherGridHit.matchesPress(grid, press.tile, press.position, press.app.component, adapter::getItem)', 'if (press.drawer) beginDrawerDrag(tile, it)'):
            self.assertIn(marker,a)
        self.assertIn('showAppActions(press.app, press.tile)',a)
        self.assertIn('onLongPress = { row ->', (L/'LauncherFolderDialogs.kt').read_text())
        self.assertIn('list.setOnItemLongClickListener',(L/'LauncherAppNamesDialog.kt').read_text())
    def test_explicit_positions(self):
        a=(L/'LauncherActivity.kt').read_text()
        for marker in ('Posicionar na grade','LauncherWorkspaceInteraction.targets(slots, app.component, columns)','favorites.slots() == slots','favorites.placeAt(app.component, target)','Linha ${target.rowFromBottom} (de baixo)'):
            self.assertIn(marker,a)
        self.assertIn('MAX_FAVORITES = 24',(L/'LauncherFavorites.kt').read_text())
    def test_uninstall_system_only(self):
        a=(L/'LauncherActivity.kt').read_text()
        s=a.split('private fun requestUninstall(')[1].split('private fun showAppActions(')[0]
        self.assertIn('if (!canRequestUninstall(app))',s)
        self.assertIn('Intent.ACTION_DELETE, Uri.fromParts("package", app.component.packageName, null)',s)
        self.assertNotIn('favorites.',s)
        self.assertNotIn('dock.',s)
        self.assertIn('if (canRequestUninstall(app)) actions.add("Desinstalar aplicativo"',a)
        self.assertIn('ApplicationInfo.FLAG_SYSTEM or android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP',a)
        for p in (R/'tool/AndroidManifest.xml',R/'android/app/src/main/AndroidManifest.xml'):
            import xml.etree.ElementTree as ET
            permissions=[e.attrib['{http://schemas.android.com/apk/res/android}name'] for e in ET.parse(p).getroot().findall('uses-permission')]
            self.assertEqual(permissions.count('android.permission.REQUEST_DELETE_PACKAGES'),1)
            self.assertNotIn('android.permission.DELETE_PACKAGES',permissions)
