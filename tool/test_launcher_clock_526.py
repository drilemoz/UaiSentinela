import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R/'tool/android/launcher_home'
class Clock526(unittest.TestCase):
    def test_native_dispatch_before_mailbox(self):
        s=(L/'LauncherActivity.kt').read_text().split('private fun openModule(module: LauncherModule)')[1].split('private fun launchApp')[0]
        self.assertLess(s.index('showClockDashboard()'),s.index('LauncherModuleRequest.offer'))
    def test_shared_refresh_and_lifecycle(self):
        s=(L/'LauncherActivity.kt').read_text()
        for x in ('clockDialog?.renderBattery(reading)','clockDialog?.renderWeather(snapshot)','clockDialog?.dialog?.dismiss()','clockDialog != null || widgetStrip.energyVisible()','refreshHomeWeather(force = true)'):
            self.assertIn(x,s)
    def test_cache_and_horizontal_panel(self):
        w=(L/'LauncherWeatherCache.kt').read_text(); p=(L/'LauncherClockDialog.kt').read_text()
        for x in ('hourlyForecast','LauncherWeatherPolicy.usable(updated, now)','sortedBy { it.time }.take(6)','retryDue(lastAttempt, elapsed)'): self.assertIn(x,w)
        for x in ('TextClock(activity)','HorizontalScrollView(activity)','renderWeather(snapshot','LauncherHeaderIcons.Kind.REFRESH','openSync()'): self.assertIn(x,p)
        self.assertNotIn('MainActivity',p)
