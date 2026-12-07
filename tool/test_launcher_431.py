import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher431(unittest.TestCase):
    def test_scope(self):
        s=(L/'LauncherBackupPolicy.kt').read_text()
        self.assertIn('listOf("launcher_home", "launcher_names", "launcher_appearance", "launcher_widgets", "launcher_gestures")',s)
        self.assertNotIn('launcher_external_widget',s)
        self.assertIn('else -> false',s)
    def test_saf_and_validation(self):
        s=(L/'LauncherBackup.kt').read_text()
        for x in ('MAX_BYTES','return validate(JSONObject','LauncherBackupPolicy.validScalar','require(sections.keys()','edit.commit()','before.getJSONObject(it)'):
            self.assertIn(x.lower(),s.lower())
    def test_activity(self):
        s=(L/'LauncherActivity.kt').read_text()
        for x in ('backupRevision != LauncherBackupStore.revision','19 -> openModule(LauncherModule.BACKUP)'):
            self.assertIn(x,s)
        self.assertNotIn('backup.onResult(',s)
        bridge=(R/'tool/android/MainActivity.kt').read_text()
        for marker in ('ACTION_CREATE_DOCUMENT','ACTION_OPEN_DOCUMENT','LauncherBackupStore(this)'):
            self.assertIn(marker,bridge)
    def test_mirror(self):
        for f in L.glob('*.kt'): self.assertEqual(f.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/f.name).read_bytes())
