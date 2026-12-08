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
        for x in ('optBoolean("draft")','preferredAbis','validAssetUrl','instanceFollowRedirects = false','maxResponseBytes'): self.assertIn(x,s)
        self.assertNotIn('fun download(', s)
        native=(N.parent/'UaiSentinelaUpdateInstaller.kt').read_text()
        for token in ('bytes > size','readBytes != expectedSize','actual != sha256','manager(context).remove','file(context, record).delete()'):
            self.assertIn(token,native)
    def test_native_installer_shared(self):
        s=(N.parent/'UaiSentinelaUpdateInstaller.kt').read_text()
        for x in ('verify(activity, expectedBuild, sha256, file(activity, record), record.getLong("size"), record.getString("version"))','archiveSignatures != installedSignatures','actual != sha256','expectedBuild <= installed.longVersionCode'): self.assertIn(x,s)
    def test_bootstrap_mirrors(self):
        for f in N.glob('*.kt'): self.assertEqual(f.read_bytes(),(R/'tool/android/launcher_home'/f.name).read_bytes())
    def test_history(self):
        s=(R/'lib/screens/app_info_history_panels.dart').read_text()
        self.assertEqual(s.count('_release410,\n  _release409,'),2)
