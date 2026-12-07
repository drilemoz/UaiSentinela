"""Contratos estáticos do atualizador nativo; não substitui compilação Android."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
N=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
def read(n): return (N/n).read_text()
class Launcher410(unittest.TestCase):
    def test_lifecycle(self):
        s=read('LauncherActivity.kt')
        for x in ('updates.onResume()', 'updates.onPause()', 'updates.destroy()', '6 -> openModule(LauncherModule.UPDATES)'): self.assertIn(x,s)
    def test_manual_actions(self):
        s=read('LauncherUpdateCenter.kt')
        for x in ('60_000','LauncherUpdateClient.check','if (foreground &&','worker.execute'): self.assertIn(x,s)
        self.assertNotIn('fun show()',s)
        self.assertNotIn('LauncherUpdateClient.download',s)
        resume=s.split('fun onResume()')[1].split('fun onPause()')[0]
        self.assertNotIn('download()',resume); self.assertNotIn('install()',resume)
    def test_download_guards(self):
        s=read('LauncherUpdateClient.kt')
        for x in ('optBoolean("draft")','preferredAbis','validAssetUrl','validRedirect','instanceFollowRedirects = false','count > asset.size','count != asset.size','actual != asset.sha256','ATOMIC_MOVE','pending.delete()','maxResponseBytes','launcher-update-${release.version.build}-${asset.sha256}.apk'): self.assertIn(x,s)
    def test_native_installer_shared(self):
        s=(N.parent/'UaiSentinelaUpdateInstaller.kt').read_text()
        for x in ('verifyLauncher','launcher-update-$expectedBuild-$sha256.apk','verify(activity, expectedBuild, sha256, apkName)','archiveSignatures != installedSignatures','actual != sha256','expectedBuild <= installed.longVersionCode'): self.assertIn(x,s)
    def test_bootstrap_mirrors(self):
        for f in N.glob('*.kt'): self.assertEqual(f.read_bytes(),(R/'tool/android/launcher_home'/f.name).read_bytes())
    def test_history(self):
        s=(R/'lib/screens/app_info_history_panels.dart').read_text()
        self.assertEqual(s.count('_release410,\n  _release409,'),2)
