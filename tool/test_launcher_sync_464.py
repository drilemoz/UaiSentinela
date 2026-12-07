from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Periodic464(unittest.TestCase):
    def test_policy(self):
        p=(T/'LauncherSyncPolicy.kt').read_text()
        self.assertIn('listOf(15, 30, 60, 120, 240, 480, 1440)',p)
        c=(T/'LauncherSyncClient.kt').read_text()
        self.assertIn('periodicInterval in LauncherSyncPolicy.intervals && location == null && applications == null',c)
        self.assertIn('pending.optJSONObject("syncPolicy")?.optInt("intervalMinutes") != periodicInterval',c)
        self.assertIn('it.put("syncPolicy", JSONObject().put("consent", true).put("intervalMinutes", periodicInterval))',c)
        self.assertLess(c.rindex('check(maySend())'),c.index('val response = post(origin, "report"'))
    def test_lifecycle_and_minimization(self):
        c=(T/'LauncherPeriodicSync.kt').read_text();a=(T/'LauncherActivity.kt').read_text()
        for marker in ('if (!active || reviewRequired) return','handler.removeCallbacks(tick)','generation == stamp','if (!online())','LauncherSyncClient.begin()','finally { LauncherSyncClient.end() }','periodicInterval = config.minutes','maySend = { active && generation == stamp }','activity.noBackupFilesDir','it.deviceId == link.deviceId'):
            self.assertIn(marker,c)
        for marker in ('previewLocation','previewApplications','startService','WorkManager','getLastKnownLocation'):
            self.assertNotIn(marker,c)
        self.assertIn('syncCenter.resume()',a.split('override fun onResume()',1)[1].split('override fun onPause()',1)[0])
        self.assertIn('syncCenter.pause()',a.split('override fun onPause()',1)[1].split('override fun onDestroy()',1)[0])
    def test_consent_and_stop(self):
        c=(T/'LauncherSyncCenter.kt').read_text();p=(T/'LauncherPeriodicSync.kt').read_text()
        self.assertIn('BooleanArray(5) { if (it == 4) current?.history ?: false else current?.selected(it) ?: false }',c)
        self.assertLess(c.index('Autorizar sincronização periódica?'),c.index('periodic.configure(link'))
        self.assertIn('stopPeriodic.setOnClickListener',c)
        self.assertIn('disabledInMemory = true',p)
        self.assertIn('file.delete()',p)
        self.assertIn('periodic.disable(); LauncherSyncClient.forget(activity)',c)
    def test_mirror(self):
        for name in ('LauncherPeriodicSync.kt','LauncherSyncClient.kt','LauncherSyncCenter.kt','LauncherSyncPolicy.kt','LauncherActivity.kt'):
            self.assertEqual((T/name).read_bytes(),(A/name).read_bytes())
