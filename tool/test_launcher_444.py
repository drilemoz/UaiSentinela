"""Contracts for unified backup; Android/Flutter runtime tests remain required."""
from pathlib import Path
import unittest
ROOT=Path(__file__).resolve().parents[1]
def read(path): return (ROOT/path).read_text()
class SharedBackup444(unittest.TestCase):
    def test_shared_native_engine(self):
        native=read('tool/android/launcher_home/LauncherBackup.kt')
        bridge=read('tool/android/MainActivity.kt')
        for marker in ('class LauncherBackupStore', 'store.export()', 'store.decode(', 'store.restoreSections(sections)', 'LauncherBackupPolicy.sections', 'before.getJSONObject(it)', 'finally { revision++ }'):
            self.assertIn(marker,native)
        for marker in ('LauncherBackupStore(this)','"snapshotHome"','"validateHome"','"restoreHome"','"pickBackup"','2 * 1024 * 1024'):
            self.assertIn(marker,bridge)
    def test_formats_and_prevalidation(self):
        service=read('lib/services/backup_export_service.dart')
        for marker in ("'schema': 2", "'format': 'uaisentinela-settings'", "'profile': payload", "'appearance': appearance", "'launcher': jsonDecode(home)", "schema == 1 && format == 'uaisentinela-launcher'", 'schema == 1 && format == null', 'maxBytes', 'exportPortableProfile()', 'saveBytesWithPicker('):
            self.assertIn(marker,service)
        for marker in ('validatePortableProfile(profile)', 'validatePortableAppearance(appearance)', "'validateHome'"):
            self.assertLess(service.index(marker),service.index('importPortableProfile(profile)'))
    def test_confirmation_and_resume(self):
        ui=read('lib/screens/storage_backup_screen.dart')
        activity=read('tool/android/launcher_home/LauncherActivity.kt')
        self.assertIn('19 -> openModule(LauncherModule.BACKUP)',activity)
        self.assertIn('backupRevision != LauncherBackupStore.revision',activity)
        self.assertIn('backupRevision = LauncherBackupStore.revision',activity)
        self.assertIn('!await _confirmRestore()',ui)
        self.assertIn('restoreSettingsBytes(bytes)',ui)
        self.assertIn('exportSettingsBackup()',ui)
    def test_scope_and_failures(self):
        policy=read('tool/android/launcher_home/LauncherBackupPolicy.kt')
        self.assertNotIn('launcher_external_widget',policy)
        settings=read('lib/services/app_settings_service.dart')
        self.assertIn('source[\'remoteAccessKey\'] = null;',settings)
        self.assertIn('strict: true',settings)
        self.assertIn('completer.completeError(error, stackTrace)',settings)
        self.assertIn('await temporary.rename(file.path)',settings)
        self.assertNotIn('await file.delete()',settings)
        self.assertIn('algumas seções podem ter sido aplicadas',read('lib/services/backup_export_service.dart'))
    def test_native_mirror(self):
        a=ROOT/'tool/android'; b=ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela'
        self.assertEqual((a/'MainActivity.kt').read_bytes(),(b/'MainActivity.kt').read_bytes())
        for n in ('LauncherBackup.kt','LauncherActivity.kt'):
            self.assertEqual((a/'launcher_home'/n).read_bytes(),(b/'launcher'/n).read_bytes())
