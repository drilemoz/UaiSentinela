import unittest
from pathlib import Path
from xml.etree import ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]
T=ROOT/'tool/android/meucelular'
A=ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela/meucelular'
S=(T/'BatteryShareService.kt').read_text()
UI=(ROOT/'lib/modules/meu_celular/remote_battery_screen.dart').read_text()
class ShareContracts(unittest.TestCase):
    def test_templates(self):
        self.assertEqual((T/'BatteryShareService.kt').read_bytes(),(A/'BatteryShareService.kt').read_bytes())
        self.assertEqual((ROOT/'tool/AndroidManifest.xml').read_bytes(),(ROOT/'android/app/src/main/AndroidManifest.xml').read_bytes())
    def test_private_service(self):
        ns='{http://schemas.android.com/apk/res/android}'
        e=next(x for x in ET.parse(ROOT/'tool/AndroidManifest.xml').getroot().findall('application/service') if x.get(ns+'name')=='.meucelular.BatteryShareService')
        self.assertEqual(e.get(ns+'exported'),'false');self.assertEqual(e.get(ns+'stopWithTask'),'true');self.assertEqual(e.get(ns+'foregroundServiceType'),'specialUse')
    def test_visible_revocable(self):
        for token in ('START_NOT_STICKY','startForeground(','.setOngoing(true)','Parar compartilhamento','areNotificationsEnabled()','client?.close()','server?.close()','pair = null','SESSION_MS = 2 * 60 * 60 * 1000L'):
            self.assertIn(token,S)
    def test_local_protocol(self):
        for token in ('localAddress(host)','privateIpv4(it.inetAddress)','POST /battery/v1 HTTP/1.1','size in 1..6000','recent.add(challenge)','TelemetryCrypto.open','TelemetryCrypto.seal','Cache-Control: no-store'):
            self.assertIn(token,S)
        self.assertNotIn('LocationManager',S)
        self.assertNotIn('SharedPreferences',S)
    def test_consent_and_status(self):
        for token in ('Autorizar compartilhamento','requestNotificationPermission','requestLocalNetworkPermission','myPhoneShareStart','myPhoneShareStop','myPhoneShareStatus','_timer?.cancel()','_resumeStatus()'):
            self.assertIn(token,UI)
        self.assertLess(UI.index('Autorizar compartilhamento'),UI.index("invokeMethod<bool>('myPhoneShareStart'"))
    def test_native_read_synchronized(self):
        self.assertIn('@Synchronized\n    fun snapshot', (T/'BatteryReader.kt').read_text())
if __name__=='__main__':unittest.main()
