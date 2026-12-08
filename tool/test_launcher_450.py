"""Static contract for removing superseded HOME interfaces without losing active paths."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
N = R / 'tool/android/launcher_home'
class Cleanup450(unittest.TestCase):
    def test_backup_only_shared_store(self):
        store=(N/'LauncherBackup.kt').read_text()
        activity=(N/'LauncherActivity.kt').read_text()
        self.assertNotIn('class LauncherBackup(',store)
        self.assertNotIn('Executors',store)
        self.assertNotIn('backup.onResult(',activity)
        self.assertIn('LauncherBackupStore.revision',activity)
        for marker in ('fun decode(', 'fun export(', 'fun restore(', 'before.getJSONObject(it)', 'finally { revision++ }'):
            self.assertIn(marker,store)
    def test_no_native_download_or_install_bypass(self):
        client=(N/'LauncherUpdateClient.kt').read_text()
        installer=(N.parent/'UaiSentinelaUpdateInstaller.kt').read_text()
        self.assertNotIn('fun download(',client)
        self.assertNotIn('verifyLauncher',installer)
        self.assertNotIn('launcher-update-',installer)
        self.assertIn('private fun openInstaller(',installer)
        self.assertIn('verify(activity, expectedBuild, sha256, file(activity, record), record.getLong("size"), record.getString("version"))',installer)
        self.assertIn('SharedReleaseQuery',client)
    def test_user_access_preserved(self):
        s=(N/'LauncherActivity.kt').read_text()
        for marker in ('19 -> openModule(LauncherModule.BACKUP)', '6 -> openModule(LauncherModule.UPDATES)', 'updates.onResume()'):
            self.assertIn(marker,s)
    def test_mirrors(self):
        android=R/'android/app/src/main/kotlin/alsistemas/uaisentinela'
        for f in N.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(android/'launcher'/f.name).read_bytes())
        self.assertEqual((N.parent/'UaiSentinelaUpdateInstaller.kt').read_bytes(),(android/'UaiSentinelaUpdateInstaller.kt').read_bytes())
