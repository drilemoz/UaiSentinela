import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Menu530(unittest.TestCase):
    def test_shared_layout_all_paths(self):
        s=(L/'LauncherContextMenu.kt').read_text()
        for token in ('fun panel(actions:', 'panel(actions) { popup.dismiss() }','panel(actions) { dialog.dismiss() }','popup.showAsDropDown(anchor','popup.showAtLocation(root','close(); action.run()','canvas.drawPath'):
            if token!='archive': self.assertIn(token,s)
        self.assertNotIn('PopupMenu(',s)
        self.assertNotIn('.setItems(',s)
    def test_real_version(self):
        for name in ('LauncherSettingsMenu.kt',):
            s=(L/name).read_text()
            self.assertIn('packageManager.getPackageInfo(',s)
            self.assertIn('info.longVersionCode',s)
        s=(L.parent/'UaiSentinelaUpdateInstaller.kt').read_text()
        self.assertIn('archive.versionName != expectedVersion',s)
        self.assertEqual(s.count('record.getString("version"))'),2)
        for marker in ('archive.packageName != activity.packageName','archive.longVersionCode != expectedBuild','archiveSignatures != installedSignatures','actual != sha256'):
            self.assertIn(marker,s)
    def test_actual_manifest_ci(self):
        s=(R/'.github/workflows/android-apk.yml').read_text()
        for marker in ('aapt" dump badging','versionCode=','versionName=','alsistemas.uaisentinela','apksigner" verify'):
            self.assertIn(marker,s)
        self.assertLess(s.index('aapt" dump badging'),s.index('Publicar APKs na Release'))
