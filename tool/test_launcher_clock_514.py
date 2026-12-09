"""Clock dashboard and touch ownership contracts, not Android UI tests."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Clock514(unittest.TestCase):
    def test_both_clocks_open_same_route(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertEqual(a.count('setOnClickListener { openModule(LauncherModule.CLOCK) }'),2)
        self.assertIn('{ openModule(LauncherModule.CLOCK) }, ::beginClockDrag',a)
        self.assertIn('setOnClickListener { openClock() }',(L/'LauncherClockRenderer.kt').read_text())
        self.assertIn('setOnLongClickListener { beginDrag(); true }',(L/'LauncherClockRenderer.kt').read_text())
        self.assertIn('::beginClockDrag',a)
        self.assertIn('16 -> { showDrawer(false); showClockActions() }',a)
        routes=(R/'lib/app/launcher_module_routes.dart').read_text()
        self.assertIn("'clock' => const ClockDashboardScreen()",routes)
        self.assertIn("ClockDashboardScreen() => 'clock'",routes)
    def test_existing_services_and_no_send(self):
        s=(R/'lib/screens/clock_dashboard_screen.dart').read_text()
        for marker in ('MapWeatherService.instance','LocationTrackingService.instance','_weather.refreshForLocation','BatterySnapshotReader','_reader.read()','alSystemsLocalStatus','openAlSystems','MapWeatherPolicy.onlineOutdated','_timer?.cancel()','ModalRoute.of(context)?.isCurrent','requestPermission: false'):
            self.assertIn(marker,s)
        for marker in ('HttpClient(', 'positionStream(', 'BatteryWatchService', 'sendReport', 'force: true'):
            self.assertNotIn(marker,s)
        native=(L/'LauncherSyncCenter.kt').read_text().split('fun localStatus()')[1].split('fun show(')[0]
        self.assertIn('LauncherSyncClient.deliveryStatus',native)
        self.assertIn('"confirmedAt" to receipt?.confirmedAt',native)
        self.assertNotIn('LauncherSyncClient.report(',native)
        self.assertNotIn('token',native)
    def test_press_timeout_and_cancellation(self):
        a=(L/'LauncherActivity.kt').read_text()
        for marker in ('handler.postDelayed(appPressMenu, LauncherWorkspaceInteraction.MENU_GRACE_MS)','handler.removeCallbacks(appPressMenu)','if (press != null && validAppPress(press))','cancelGridTouch()','gridPressPoint = event.rawX to event.rawY'):
            self.assertIn(marker,a)
        self.assertIn('release -> Press.MENU',(L/'LauncherWorkspaceInteraction.kt').read_text())
    def test_catalog_and_launch_guard(self):
        a=(L/'LauncherActivity.kt').read_text()
        for marker in ('if (gridPressPoint != null || pendingAppPress != null || localDrag != null)','handler.postDelayed({ publish() }, 120L)','if (appActionsPopup != null) { catalogAfterPopup = { publish() }; return }','setOnDismissListener {','Organizar e arrastar','externalLaunchGate.begin(app.component, now)','if (drawer) showDrawer(false)\n            launchApp(app)'):
            self.assertIn(marker,a)
