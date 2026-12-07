from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class LocationSync460(unittest.TestCase):
    def test_preview_and_explicit_confirmation(self):
        c=(T/'LauncherSyncCenter.kt').read_text();s=(T/'LauncherSyncClient.kt').read_text()
        self.assertIn('booleanArrayOf(false, false, false, false, false, false, false)',c)
        self.assertLess(c.index('LauncherSyncClient.previewLocation(activity, origin)'),c.index('setTitle("Enviar relatório agora?")'))
        self.assertIn('selected[4] && location == null',c)
        self.assertIn('selected[0], selected[1], selected[2], selected[3], location',c)
        self.assertIn('pending.has("location") != (location != null)',s)
    def test_location_minimization(self):
        s=(T/'LauncherSyncClient.kt').read_text().split('fun previewLocation(',1)[1].split('data class ReportReceipt',1)[0]
        for marker in ('ACCESS_COARSE_LOCATION','getLastKnownLocation(LocationManager.NETWORK_PROVIDER)','900_000L','round(fix.latitude * 100) / 100','round(fix.longitude * 100) / 100','accuracy + 2_000.0','appendInstant(3)','86_400_000L'):
            self.assertIn(marker,s)
        for marker in ('requestLocationUpdates','getCurrentLocation','GPS_PROVIDER','startService'):
            self.assertNotIn(marker,s)
    def test_pending_encryption_and_mirrors(self):
        s=(T/'LauncherSyncClient.kt').read_text().split('private fun readReport(',1)[1].split('fun previewLocation(',1)[0]
        for marker in ('AES/GCM/NoPadding','cipher.updateAAD(prefix)','cipher.doFinal','stream.write(encrypted)','else bytes'):
            self.assertIn(marker,s)
        for n in ('LauncherSyncCenter.kt','LauncherSyncClient.kt'):
            self.assertEqual((T/n).read_bytes(),(A/n).read_bytes())
