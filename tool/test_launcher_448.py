from pathlib import Path
import unittest
R = Path(__file__).resolve().parents[1]
T = R/'tool/android'
A = R/'android/app/src/main/kotlin/alsistemas/uaisentinela'
class SharedAlSystems448(unittest.TestCase):
    def test_build31_lint(self):
        s=(R/'lib/services/appearance_settings_service.dart').read_text()
        self.assertIn('onError: (Object _, StackTrace _) {}',s)
        self.assertNotIn('StackTrace __',s)
        self.assertIn('await temp.rename(file.path)',s)
    def test_shared_native_panel(self):
        s=(R/'lib/screens/settings_screen.dart').read_text()
        self.assertIn("invokeMethod<bool>('openAlSystems')",s)
        self.assertIn('onTap: () => _openAlSystems(context)',s)
        m=(T/'MainActivity.kt').read_text()
        self.assertIn('LauncherSyncCenter(this).also',m)
        self.assertIn('check(alSystemsUiResumed && !isFinishing && !isDestroyed)',m)
        self.assertIn('alSystemsCenter?.close()',m)
        self.assertIn('10 -> syncCenter.show()', (T/'launcher_home/LauncherActivity.kt').read_text())
    def test_local_only_configuration(self):
        s=(T/'launcher_home/LauncherSyncCenter.kt').read_text()
        for token in ('al-sync-installation-id','al-sync-server-origin','noBackupFilesDir','serverFile.finishWrite','serverFile.failWrite','Salvar endereço','Remover endereço','Sincronização: envio manual; sem coleta automática','não verificado'):
            self.assertIn(token,s)
        for token in ('HttpURLConnection','startService(', 'postDelayed(', 'getLastKnownLocation'):
            self.assertNotIn(token,s)
    def test_mirrors(self):
        for f in ('MainActivity.kt','launcher_home/LauncherSyncPolicy.kt','launcher_home/LauncherSyncCenter.kt'):
            self.assertEqual((T/f).read_bytes(),(A/f.replace('launcher_home/','launcher/')).read_bytes())
