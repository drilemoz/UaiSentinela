from pathlib import Path
import unittest
R = Path(__file__).resolve().parents[1]
L = R/'tool/android/launcher_home'
A = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class SyncWidget517(unittest.TestCase):
    def test_existing_destination(self):
        self.assertIn('AL_SYSTEMS(NativeModule.AL_SYSTEMS.id, NativeModule.AL_SYSTEMS.label)', (L/'LauncherWidgetPolicy.kt').read_text())
        self.assertIn('if (sync) it.setOnClickListener { onSync() }', (L/'LauncherWidgetStrip.kt').read_text())
    def test_read_only_and_worker(self):
        s = (L/'LauncherSyncCenter.kt').read_text().split('fun widgetSummary()')[1].split('fun show(')[0]
        self.assertIn('val local = localStatus()', s)
        self.assertIn('local["confirmedAt"]', s)
        self.assertIn('local["pending"] == true', s)
        for marker in ('report(', 'token', 'requestPermissions', 'HttpURLConnection'):
            self.assertNotIn(marker,s)
        activity = (L/'LauncherActivity.kt').read_text().split('widgetStrip = LauncherWidgetStrip')[1].split('desktopClock =')[0]
        self.assertIn('worker.execute {',activity)
        self.assertIn('syncCenter.widgetSummary()',activity)
        self.assertIn('handler.post {',activity)
    def test_visibility_and_refresh(self):
        s = (L/'LauncherWidgetStrip.kt').read_text()
        for marker in ('HomeWidget.AL_SYSTEMS -> LauncherRefreshPolicy.SYNC_STATUS_MS','syncEpoch++','epoch != syncEpoch','config.widget == HomeWidget.AL_SYSTEMS && syncBusy','view.visibility != View.VISIBLE','syncBusy = false'):
            self.assertIn(marker,s)
        self.assertIn('SYNC_STATUS_MS = 60_000L',(L/'LauncherRefreshPolicy.kt').read_text())
        self.assertIn('onClosed()', (L/'LauncherSyncCenter.kt').read_text())
    def test_mirrors(self):
        for n in ('LauncherActivity.kt','LauncherWidgetPolicy.kt','LauncherWidgetStrip.kt','LauncherSyncCenter.kt','LauncherRefreshPolicy.kt'):
            self.assertEqual((L/n).read_bytes(),(A/n).read_bytes())
