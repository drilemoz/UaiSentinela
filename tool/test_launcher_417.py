from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
L = ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher417(unittest.TestCase):
    def test_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(), (ROOT/'tool/android/launcher_home'/p.name).read_bytes())
    def test_user_action_and_lifecycle(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('10 -> syncCenter.show()',a)
        self.assertEqual(a.count('syncCenter.close()'),2)
        self.assertIn('HomeShortcut.AL_SYSTEMS -> onSync()', (L/'LauncherWidgetStrip.kt').read_text())
        self.assertIn('AL_SYSTEMS(NativeModule.AL_SYSTEMS.id, NativeModule.AL_SYSTEMS.label)', (L/'LauncherWidgetPolicy.kt').read_text())
    def test_local_only(self):
        s=(L/'LauncherSyncCenter.kt').read_text()
        for marker in ('noBackupFilesDir','AtomicFile','finishWrite','failWrite','NET_CAPABILITY_VALIDATED','LauncherSyncPolicy.DEFAULT_ORIGIN','Sincronização: envio manual; sem coleta automática','createId(); saveServer(origin)','setPositiveButton("Autorizar")'):
            self.assertIn(marker,s)
        for marker in ('HttpURLConnection','https://','startService(', 'postDelayed(', 'ANDROID_ID','getLastKnownLocation','getDeviceId','getImei'):
            self.assertNotIn(marker,s)
    def test_existing_permission_only(self):
        self.assertIn('android.permission.ACCESS_NETWORK_STATE',(ROOT/'android/app/src/main/AndroidManifest.xml').read_text())
