from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class History465(unittest.TestCase):
    def test_history_contract(self):
        s=(T/'LauncherSyncClient.kt').read_text()
        self.assertIn('shareHistory: Boolean = false',s)
        self.assertIn('require(!shareHistory || basicBattery || shareResources)',s)
        self.assertIn('pending.has("healthHistory") != shareHistory',s)
        self.assertIn('if (shareHistory) it.put("healthHistory", JSONObject().put("consent", true))',s)
    def test_manual_and_periodic_consent(self):
        c=(T/'LauncherSyncCenter.kt').read_text(); p=(T/'LauncherPeriodicSync.kt').read_text()
        self.assertIn('selected[6] && !selected[0] && !selected[2]',c)
        self.assertIn('shareHistory = selected[6]',c)
        self.assertIn('picks[4] && !picks[0] && !picks[2]',c)
        self.assertIn('periodic.configure(link, intervals[chosen], mask, picks[4])',c)
        self.assertIn('data.optBoolean("history", false)',p)
        self.assertIn('shareHistory = config.history',p)
        self.assertIn('(!history || mask and 5 != 0)',p)
        self.assertNotIn('previewLocation',p); self.assertNotIn('previewApplications',p)
    def test_diagnostics_minimized(self):
        s=(T/'LauncherSyncClient.kt').read_text(); c=(T/'LauncherSyncCenter.kt').read_text()
        self.assertLess(s.index('require(response.getInt("sequence")'),s.index('.put("lastConfirmedAt", Instant.now().toString())'))
        b=s.split('fun deliveryStatus(',1)[1].split('private fun batteryBasic',1)[0]
        self.assertNotIn('link.token',b); self.assertNotIn('post(',b)
        self.assertIn('pending?.has("healthHistory")',b)
        d=c.split('diagnose.setOnClickListener',1)[1].split('sendReport.setOnClickListener',1)[0]
        self.assertIn('checkServer.performClick()',d); self.assertNotIn('LauncherSyncClient.report(',d); self.assertNotIn('link.token',d)
    def test_mirrors(self):
        for n in ('LauncherSyncClient.kt','LauncherSyncCenter.kt','LauncherPeriodicSync.kt'):
            self.assertEqual((T/n).read_bytes(),(A/n).read_bytes())
