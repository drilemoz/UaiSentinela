"""Integration contracts; runtime JobScheduler/DownloadManager requires Android."""
from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
def read(p): return (R/p).read_text()
class UpdateAutomation581(unittest.TestCase):
    def test_single_native_queue(self):
        n=read('tool/android/UaiSentinelaUpdateInstaller.kt')
        self.assertEqual(n.count('manager(context).enqueue(request)'),1)
        self.assertIn('releaseWorker.execute',n.split('fun scheduledCheck')[1])
        self.assertIn('if (state["state"] in listOf("queued", "running", "paused"))',n)
        self.assertIn('UpdateSchedule.suppress(context',n)
        self.assertIn('UpdateAutomationPolicy.retryAllowed',n)
        self.assertIn('UpdateAutomationPolicy.enoughSpace',n)
        self.assertIn('Build.SUPPORTED_ABIS.none',n)
    def test_opt_in_persistent_no_auto_install(self):
        s=read('tool/android/launcher_home/UpdateSchedule.kt')
        self.assertIn('getBoolean("enabled", false)',s)
        self.assertIn('getBoolean("wifiOnly", true)',s)
        self.assertIn('.setPersisted(true).setPeriodic',s)
        self.assertIn('setRequiresStorageNotLow(true)',s)
        self.assertNotIn('openInstaller',s)
        self.assertIn('android.permission.BIND_JOB_SERVICE',read('tool/AndroidManifest.xml'))
        self.assertIn('sentinela_update_preferences.xml',read('tool/android/gemini_backup_rules.xml'))
    def test_release_notes_and_immutable_published(self):
        w=read('.github/workflows/android-apk.yml')
        self.assertIn('--notes-file "$NOTES" --draft',w)
        self.assertIn('NOTES="RELEASE-${APP_VERSION%+*}.md"',w)
        self.assertNotIn('--generate-notes',w)
        self.assertIn('verify_uploaded\n              exit 0',w)
    def test_mirrors(self):
        for file in ['UpdateSchedule.kt','UpdateAutomationPolicy.kt','LauncherUpdateClient.kt']:
            self.assertEqual(read('tool/android/launcher_home/'+file),read('android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/'+file))
        self.assertEqual(read('tool/android/UaiSentinelaUpdateInstaller.kt'),read('android/app/src/main/kotlin/alsistemas/uaisentinela/UaiSentinelaUpdateInstaller.kt'))
    def test_history_independent(self):
        s=read('lib/services/github_release_update_service.dart')
        self.assertIn('static List<UaiSentinelaGitHubRelease> history',s)
        self.assertIn("entry['prerelease'] == true",s)
        self.assertIn('notesSummary',s)
        self.assertIn('historyError',s)
        self.assertIn('Sem descrição publicada.',s)
