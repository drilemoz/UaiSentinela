"""Static integration contracts. Android DownloadManager runtime remains a device test."""
from pathlib import Path
import unittest
import re
R = Path(__file__).resolve().parents[1]
def read(n): return (R/n).read_text()
class Update501(unittest.TestCase):
    def test_native_queue_and_journal(self):
        native = read('tool/android/UaiSentinelaUpdateInstaller.kt')
        for token in ('DownloadManager.Request(Uri.parse(asset.url))',
                      'setDestinationInExternalFilesDir', 'manager(context).enqueue(request)',
                      'AtomicFile(File(context.noBackupFilesDir', 'journal.finishWrite(output)',
                      'setAllowedOverMetered(!wifiOnly)', 'setAllowedOverRoaming(false)',
                      'NETWORK_WIFI', 'VISIBILITY_VISIBLE', 'STATUS_PAUSED', 'STATUS_SUCCESSFUL',
                      'manager(context).remove', 'record.getLong("build") <= installed(context).build'):
            self.assertIn(token, native)
        self.assertNotIn('VISIBILITY_VISIBLE_NOTIFY_COMPLETED', native)
        self.assertNotIn('VISIBILITY_HIDDEN', native)
        self.assertEqual(native, read('android/app/src/main/kotlin/alsistemas/uaisentinela/UaiSentinelaUpdateInstaller.kt'))
    def test_ready_only_after_verification(self):
        native = read('tool/android/UaiSentinelaUpdateInstaller.kt')
        success = native.split('DownloadManager.STATUS_SUCCESSFUL ->')[1].split('private fun install(')[0]
        self.assertLess(success.index('verify(context'), success.index('response(record, "ready"'))
        install = native.split('private fun install(')[1].split('private fun verify(')[0]
        self.assertLess(install.index('val apk = verify('), install.index('openInstaller(activity, apk)'))
        for token in ('LauncherUpdateClient.check(installed(context)', '== asset.sha256',
                      '== asset.size', 'apk.length() != expectedSize', 'actual != sha256',
                      'archiveSignatures != installedSignatures', 'archive.packageName != activity.packageName'):
            # existing package check is archive.packageName
            self.assertIn(token, native)
        self.assertIn('path="Download/sentinela-updates/"', read('tool/android/uaisentinela_update_file_paths.xml'))
    def test_restore_and_explicit_actions(self):
        dart = read('lib/services/github_release_update_service.dart')
        screen = read('lib/screens/github_updates_screen.dart')
        for token in ("'downloadStatus'", "'downloadStart'", "'downloadCancel'", 'await refreshDownload()', 'readyToInstall = state ==', 'bool wifiOnly = true'):
            self.assertIn(token, dart)
        automatic = dart.split('Future<UaiSentinelaGitHubRelease?> checkOnForeground()')[1].split('void dismiss')[0]
        self.assertNotIn('downloadStart', automatic)
        self.assertNotIn('install(', automatic)
        for token in ('Timer.periodic', '_poll?.cancel()', 'AppLifecycleState.resumed', 'Descartar APK baixado', 'Baixar somente por Wi-Fi', 'confirmed == true'):
            self.assertIn(token, screen)
    def test_categories_keep_all_actions(self):
        a = read('tool/android/launcher_home/LauncherActivity.kt')
        groups = a.split('private fun showLauncherSettings()')[1].split('fun dispatch')[0]
        self.assertIn('"Atualizações e backup" to listOf(6, 19, 29)', groups)
        ids = [int(i) for g in re.findall(r'to listOf\(([^)]+)\)', groups) for i in g.split(',')]
        self.assertEqual(sorted(ids), list(range(33)))
        self.assertIn('summaries.getOrElse(index)', read('tool/android/launcher_home/LauncherSettingsMenu.kt'))
