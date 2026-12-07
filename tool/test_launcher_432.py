import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher432(unittest.TestCase):
    def test_home_guard(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('homeIntentSeen = true',s)
        self.assertIn('outState.putBoolean("homeIntentSeen", homeIntentSeen)',s)
        self.assertIn('LauncherHomePolicy.mayFinishPreview',s)
        self.assertIn('status.resolved.packageName != "android"',s)
        self.assertIn('!homeSeen && roleHeld == false && !resolvedSelf && resolvedOther',(L/'LauncherHomePolicy.kt').read_text())
    def test_back_api_isolation(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertNotIn('android.window.OnBackInvoked',s)
        self.assertIn('Build.VERSION.SDK_INT >= 33',s)
        self.assertIn('@RequiresApi(33)',(L/'LauncherBackApi33.kt').read_text())
    def test_report_allowlist_and_export(self):
        s=(L/'LauncherDiagnostics.kt').read_text()
        for marker in ('AppDiagnostics.report','ACTION_CREATE_DOCUMENT','text/plain','worker.execute','openOutputStream','pendingIncidents','processPssKiB','launcher-error','anrMethodsPartial'):
            self.assertIn(marker,s)
        for marker in ('optString("transmission")','optString("lastUiAction")','optString("details")','optString("flutter")'):
            self.assertNotIn(marker,s)
    def test_early_crash_and_stages(self):
        s=(R/'tool/android/AppDiagnostics.kt').read_text()
        self.assertLess(s.index('session = UUID.randomUUID().toString()'),s.index('Thread.setDefaultUncaughtExceptionHandler'))
        self.assertEqual(s.count('session = UUID.randomUUID().toString()'),1)
        self.assertIn('.put("launcherStage", lastLauncherStage)',s)
        self.assertIn('delegate.uncaughtException(thread, error)',s)
        self.assertIn('error.stackTrace.take(20)',s)
        self.assertNotIn('error.message',s.split('fun launcherFailure')[1].split('private fun activityState')[0])
    def test_preferences_fallback(self):
        for file, marker in [('LauncherFavorites.kt', 'pagePreference'), ('LauncherNames.kt', 'clockPreference')]:
            source = (L/file).read_text()
            self.assertIn('catch (error: ClassCastException)', source)
            self.assertIn(marker, source)
    def test_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
        self.assertEqual((R/'tool/android/AppDiagnostics.kt').read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/AppDiagnostics.kt').read_bytes())
