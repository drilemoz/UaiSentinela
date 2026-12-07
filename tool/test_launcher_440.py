"""Cross-release static regression contracts (no Android runtime)."""
import unittest
from pathlib import Path
import xml.etree.ElementTree as ET
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher440(unittest.TestCase):
    def test_pause_invalidates_visual_report_only(self):
        s=(L/'LauncherDiagnostics.kt').read_text()
        self.assertIn('displayGeneration++',s.split('fun onPause()')[1].split('fun close()')[0])
        self.assertIn('ticket != displayGeneration',s)
        self.assertIn('ticket == displayGeneration',s)
        self.assertNotIn('displayGeneration',s.split('fun onResult(')[1].split('private fun report(')[0])
        self.assertIn('diagnostics.onPause()', (L/'LauncherActivity.kt').read_text().split('override fun onPause()')[1].split('override fun onDestroy()')[0])
    def test_activity_instance_identity(self):
        s=(R/'tool/android/AppDiagnostics.kt').read_text()
        self.assertIn('IdentityHashMap<Activity, String>()',s)
        self.assertIn('if (state == "destroyed") activityStates.remove(activity) else activityStates[activity] = state',s)
        self.assertIn('it.key.javaClass.simpleName',s)
    def test_event_observed_before_queue(self):
        s=(R/'tool/android/AppDiagnostics.kt').read_text().split('fun event(')[1].split('fun trimMemory(')[0]
        self.assertLess(s.index('val observedAt = System.currentTimeMillis()'),s.index('worker.execute'))
        self.assertIn('put("at", observedAt)',s)
    def test_home_task_isolation(self):
        ns='{http://schemas.android.com/apk/res/android}'
        for p in [R/'tool/AndroidManifest.xml',R/'android/app/src/main/AndroidManifest.xml']:
            activities=ET.parse(p).findall('.//activity')
            home=next(a for a in activities if a.get(ns+'name')=='.launcher.LauncherActivity')
            main=next(a for a in activities if a.get(ns+'name')=='.MainActivity')
            self.assertEqual(home.get(ns+'excludeFromRecents'),'true')
            self.assertNotEqual(main.get(ns+'excludeFromRecents'),'true')
            self.assertNotEqual(home.get(ns+'taskAffinity'),main.get(ns+'taskAffinity'))
    def test_no_destructive_external_launch(self):
        s=(L/'LauncherApps.kt').read_text().split('fun start(')[1]
        for forbidden in ('FLAG_ACTIVITY_CLEAR_TASK','FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS','FLAG_ACTIVITY_NO_HISTORY','finishAndRemoveTask','killBackgroundProcesses','forceStopPackage'):
            self.assertNotIn(forbidden,s)
        self.assertIn('service.startMainActivity',s)
    def test_mirrors(self):
        for f in L.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/f.name).read_bytes())
        self.assertEqual((R/'tool/android/AppDiagnostics.kt').read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/AppDiagnostics.kt').read_bytes())
