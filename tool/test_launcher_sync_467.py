from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Sync467(unittest.TestCase):
    def test_expiry_before_transport(self):
        s=(T/'LauncherSyncClient.kt').read_text()
        for name,route in [('report','report'),('capabilities','capabilities')]:
            b=s.split('fun '+name+'(',1)[1]
            self.assertLess(b.index('requireCurrent(link)'),b.index('post(origin, "'+route+'"'))
        c=(T/'LauncherSyncCenter.kt').read_text()
        self.assertIn('LauncherSyncPolicy.linkState(',c)
        self.assertIn('val expired = linkState != LauncherSyncPolicy.LinkState.SAVED',c)
        self.assertIn('EXPIRED("Vínculo vencido")',(T/'LauncherSyncPolicy.kt').read_text())
        self.assertIn('!running && connected && !expired',c)
    def test_ack_strict(self):
        s=(T/'LauncherSyncClient.kt').read_text()
        self.assertLess(s.index('response.opt("sequence") is Int'),s.index('saved.put("sequence", receipt.sequence)'))
        self.assertIn('result.opt("protocol") is Int',s)
    def test_periodic_pause_preserves_consent(self):
        s=(T/'LauncherPeriodicSync.kt').read_text()
        self.assertIn('if (!active || reviewRequired) return',s)
        self.assertIn('needsReview = LauncherSyncPolicy.requiresReview(e.status)',s)
        self.assertIn('if (needsReview) {\n                        reviewRequired = true\n                        handler.removeCallbacks(tick)',s)
        self.assertIn('disabledInMemory = false\n        reviewRequired = false',s)
        self.assertNotIn('previewLocation',s)
        self.assertNotIn('previewApplications',s)
    def test_mirrors(self):
        for n in ('LauncherSyncPolicy.kt','LauncherSyncClient.kt','LauncherPeriodicSync.kt','LauncherSyncCenter.kt'):
            self.assertEqual((T/n).read_bytes(),(A/n).read_bytes())
