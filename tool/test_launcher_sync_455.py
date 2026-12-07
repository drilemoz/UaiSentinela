from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
class LauncherSync455(unittest.TestCase):
    def test_contract(self):
        s=(T/'LauncherSyncClient.kt').read_text()
        self.assertIn('const val SERVER_APP_ID = "uai-sentinela"',s)
        for marker in ('/api/sync/v1/','"appId"','"code"','"consent", true','"Authorization", "Bearer $token"','route == "pair" || route == "capabilities"','instanceFollowRedirects = false','link.origin == origin'):
            self.assertIn(marker,s)
    def test_secret_and_limits(self):
        s=(T/'LauncherSyncClient.kt').read_text()
        for marker in ('AndroidKeyStore','AES/GCM/NoPadding','noBackupFilesDir','AtomicFile','Link(redacted)','if (route == "report") 32768 else 2048','<= 16384'):
            self.assertIn(marker,s)
    def test_explicit_action(self):
        s=(T/'LauncherSyncCenter.kt').read_text()
        for marker in ('Autorizar vínculo?', 'setPositiveButton("Autorizar")','val checkServer = action("Verificar")','Revogue também o vínculo no painel','envio manual; sem coleta automática','LauncherSyncClient.begin()'):
            self.assertIn(marker,s)
        self.assertNotIn('startService(',s)
    def test_mirror(self):
        for name in ('LauncherSyncCenter.kt','LauncherSyncClient.kt'):
            self.assertEqual((T/name).read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/name).read_bytes())
