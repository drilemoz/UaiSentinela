import unittest
from pathlib import Path
from xml.etree import ElementTree as ET
ROOT = Path(__file__).resolve().parents[1]
T = ROOT/'tool/android/meucelular'
A = ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela/meucelular'
M = ROOT/'lib/modules/meu_celular'
class WatchContracts(unittest.TestCase):
    def test_templates(self):
        for name in ('BatteryWatchService.kt','BatteryAlertPolicy.kt'):
            self.assertEqual((T/name).read_bytes(),(A/name).read_bytes())
        self.assertEqual((ROOT/'tool/AndroidManifest.xml').read_bytes(),(ROOT/'android/app/src/main/AndroidManifest.xml').read_bytes())
    def test_service_private(self):
        root=ET.parse(ROOT/'tool/AndroidManifest.xml').getroot(); ns='{http://schemas.android.com/apk/res/android}'
        service=next(x for x in root.findall('application/service') if x.get(ns+'name')=='.meucelular.BatteryWatchService')
        self.assertEqual(service.get(ns+'exported'),'false')
        self.assertEqual(service.get(ns+'stopWithTask'),'false')
        self.assertEqual(service.get(ns+'foregroundServiceType'),'specialUse')
    def test_service_visible_stop(self):
        s=(T/'BatteryWatchService.kt').read_text()
        for token in ('START_NOT_STICKY','startForeground(','.setOngoing(true)','"Parar"','handler.removeCallbacksAndMessages(null)','areNotificationsEnabled()','15_000L'):
            self.assertIn(token,s)
    def test_ui_permission(self):
        s=(M/'battery_watch_tile.dart').read_text()
        for token in ('Monitorar este aparelho?', 'requestNotificationPermission','myPhoneWatchStart','myPhoneWatchStop','myPhoneWatchStatus'):
            self.assertIn(token,s)
        self.assertIn('const BatteryWatchTile()', (M/'meu_celular_screen.dart').read_text())
    def test_retry_session_only(self):
        s=(M/'remote_battery_screen.dart').read_text()
        for token in ('_retryAt = null','state == AppLifecycleState.resumed','5 * (1 << (_failures - 1))','_poll(manual: true)'):
            self.assertIn(token,s)
if __name__=='__main__':unittest.main()
