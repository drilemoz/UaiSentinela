from pathlib import Path
import re
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class NetworkSync459(unittest.TestCase):
    def test_explicit_consent_and_retry(self):
        c=(T/'LauncherSyncCenter.kt').read_text(); s=(T/'LauncherSyncClient.kt').read_text()
        self.assertIn('booleanArrayOf(false, false, false, false, false, false, false)',c)
        self.assertIn('selected[0], selected[1], selected[2], selected[3]',c)
        self.assertIn('setPositiveButton("Confirmar")',c)
        self.assertIn('pending.has("networkDetails") != shareNetwork',s)
        self.assertIn('if (shareNetwork) it.put("networkDetails", networkSnapshot(context))',s)
        self.assertEqual(s.count('networkSnapshot(context)'),1)
    def test_network_contract_and_minimization(self):
        s=(T/'LauncherSyncClient.kt').read_text().split('private fun networkSnapshot(',1)[1].split('private fun post(',1)[0]
        self.assertEqual(set(re.findall(r'\.put\("(\w+)"',s)),{'consent','transport','validated','metered','signalLevel','downstreamKbps','upstreamKbps'})
        for marker in ('manager.activeNetwork','NET_CAPABILITY_VALIDATED','NET_CAPABILITY_NOT_METERED','TRANSPORT_VPN','TRANSPORT_WIFI','TRANSPORT_CELLULAR','TRANSPORT_ETHERNET','"offline"','"unknown"','Build.VERSION_CODES.Q','-126..-1','calculateSignalLevel(it, 5)','1..10000000','JSONObject.NULL'):
            self.assertIn(marker,s)
        for marker in ('getSSID','getBSSID','TelephonyManager','getLinkProperties','getAllCellInfo','openConnection','getConnectionInfo'):
            self.assertNotIn(marker,s)
    def test_mirrors_and_history(self):
        for n in ('LauncherSyncCenter.kt','LauncherSyncClient.kt'):
            self.assertEqual((T/n).read_bytes(),(A/n).read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release459,'),2)
        self.assertIn('android.permission.ACCESS_NETWORK_STATE',(R/'tool/AndroidManifest.xml').read_text())
