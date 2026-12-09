"""Static contracts: device-level recents behavior remains unverified."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher433(unittest.TestCase):
    def test_platform_dispatch(self):
        s=(L/'LauncherApps.kt').read_text()
        self.assertIn('service.startMainActivity(app.component, android.os.Process.myUserHandle(), null, null)',s)
        self.assertIn('context.startActivity(Intent.makeMainActivity(app.component))',s)
        self.assertNotIn('catch',s.split('fun start(context:')[1])
    def test_launch_guard(self):
        s=(L/'LauncherActivity.kt').read_text().split('private fun launchExternalApp')[1].split('private fun launchSafely')[0]
        for marker in ('!active || isFinishing || isDestroyed','externalLaunchGate.begin(app.component, now)','LauncherApps.start(this, app)','externalLaunchDispatched','catch (error: Exception)','externalLaunchGate.complete(app.component, SystemClock.elapsedRealtime(), dispatched)'):
            self.assertIn(marker,s)
        self.assertIn('duplicateWindowMs: Long = 600L',(L/'LauncherLaunchGate.kt').read_text())
        self.assertNotIn('finish()',s)
    def test_home_return(self):
        s=(L/'LauncherActivity.kt').read_text()
        b=s.split('private fun returnToWorkspace()')[1].split('override fun onWindowFocusChanged')[0]
        self.assertIn('if (drawer) showDrawer(false)',b)
        self.assertIn('if (organizing) setOrganizing(false)',b)
        self.assertEqual(s.split('override fun onNewIntent')[1].split('private fun returnToWorkspace')[0].count('returnToWorkspace()'),2)
    def test_report_scope(self):
        s=(L/'LauncherDiagnostics.kt').read_text()
        self.assertIn('não confirma a saída de aplicativos externos',s)
        self.assertIn('activity.isTaskRoot',s)
    def test_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
