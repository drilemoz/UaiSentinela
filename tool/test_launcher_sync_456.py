from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
class LauncherSync456(unittest.TestCase):
    def test_minimal_report(self):
        s=(T/'LauncherSyncClient.kt').read_text(); b=s.split('fun report(context:',1)[1].split('private fun post(',1)[0]
        for k in ('sequence','appVersion','state','sent','received','pending'):
            self.assertIn('put("'+k+'"',b)
        self.assertIn('applications: JSONObject? = null',b)
        self.assertIn('if (applications != null) it.put("applications", applications)',b)
        self.assertIn('post(origin, "report", payload, link.token)',b)
    def test_retry_and_ack(self):
        s=(T/'LauncherSyncClient.kt').read_text(); b=s.split('fun report(context:',1)[1].split('private fun post(',1)[0]
        self.assertIn('saved.optJSONObject("pending") ?: run',b)
        self.assertLess(b.index('writeReport(context, saved)'),b.index('post(origin, "report"'))
        self.assertLess(b.index('response.opt("accepted") == true'),b.index('saved.put("sequence", receipt.sequence)'))
        self.assertIn('response.getInt("sequence") == payload.getInt("sequence")',b)
    def test_link_and_manual_consent(self):
        s=(T/'LauncherSyncClient.kt').read_text(); c=(T/'LauncherSyncCenter.kt').read_text()
        self.assertIn('saved.getString("deviceId") == link.deviceId && saved.getString("origin") == link.origin',s)
        self.assertIn('reportFile(context).delete()',s)
        self.assertIn('setTitle("Enviar relatório a $origin?")',c)
        self.assertIn('setPositiveButton("Enviar")',c)
        self.assertIn('409 -> "Conflito de sequência.',c)
        self.assertNotIn('postDelayed(',c)
