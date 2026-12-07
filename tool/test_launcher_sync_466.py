from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class SyncQr466(unittest.TestCase):
    def test_isolated_scanner(self):
        s=(T/'LauncherSyncQrActivity.kt').read_text()
        self.assertIn('FLAG_SECURE',s)
        self.assertIn('LauncherSyncPolicy::invitationFromQr',s)
        self.assertNotIn('LauncherSyncClient.pair',s)
        self.assertNotIn('LauncherSyncClient.report',s)
        for f in ('tool/AndroidManifest.xml','android/app/src/main/AndroidManifest.xml'):
            ns='{http://schemas.android.com/apk/res/android}'
            act=next(x for x in ET.parse(R/f).iter('activity') if x.get(ns+'name')=='.launcher.LauncherSyncQrActivity')
            self.assertEqual(act.get(ns+'exported'),'false')
            self.assertEqual(act.findall('intent-filter'),[])
    def test_format_and_entrypoint(self):
        s=(T/'LauncherSyncPolicy.kt').read_text(); d=(R/'lib/screens/al_sync_qr_screen.dart').read_text()
        self.assertIn('alsistemas-sync-v1:',s); self.assertIn('alsistemas-sync-v1:',d)
        self.assertIn('raw.length != prefix.length + 97',s)
        self.assertIn('raw.length != 116',d)
        self.assertIn("@pragma('vm:entry-point')\nvoid alSyncQrMain()",(R/'lib/main.dart').read_text())
        self.assertIn('MobileScanner(',d)
    def test_result_requires_confirmation(self):
        s=(T/'LauncherSyncCenter.kt').read_text(); a=(T/'LauncherActivity.kt').read_text()
        self.assertIn('setText(scannedCode)',s)
        self.assertIn('Salve o endereço antes de ler o QR',s)
        self.assertIn('syncCenter.show(code?.takeIf(LauncherSyncClient::validCode))',a)
        self.assertNotIn('pair.performClick()',s)
        self.assertIn('setPositiveButton("Autorizar")',s)
    def test_mirrors(self):
        for name in ('LauncherSyncQrActivity.kt','LauncherSyncCenter.kt','LauncherActivity.kt','LauncherSyncPolicy.kt'):
            self.assertEqual((T/name).read_bytes(),(A/name).read_bytes())
