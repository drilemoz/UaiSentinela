from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class SyncCenter462(unittest.TestCase):
    def test_appearance(self):
        s=(T/'LauncherSyncCenter.kt').read_text()
        for marker in ('LauncherDesign.read(activity)','ContextThemeWrapper','Theme_Material_Light_Dialog_Alert','design.shape(ui, design.background','design.interactive(ui','advancedContent.visibility','setup.visibility','reports.visibility','Como conectar'):
            self.assertIn(marker,s)
        self.assertNotIn('Button(activity)',s)
        self.assertNotIn('Criar ID',s)
    def test_authorized_setup(self):
        s=(T/'LauncherSyncCenter.kt').read_text()
        part=s.split('pair.setOnClickListener',1)[1].split('checkServer.setOnClickListener',1)[0]
        for marker in ('LauncherSyncClient.validCode(code)','setTitle("Autorizar vínculo?")','setPositiveButton("Autorizar")','createId(); saveServer(origin)','LauncherSyncClient.pair','LauncherSyncClient.capabilities','version, false, false, false, false','Vínculo salvo;'):
            self.assertIn(marker,part)
        self.assertLess(part.index('setPositiveButton("Autorizar")'),part.index('createId(); saveServer(origin)'))
        self.assertLess(part.index('LauncherSyncClient.pair'),part.index('LauncherSyncClient.capabilities'))
        self.assertLess(part.index('LauncherSyncClient.capabilities'),part.index('LauncherSyncClient.report'))
        self.assertIn('https://painel.iguatama.online',(T/'LauncherSyncPolicy.kt').read_text())
    def test_panel_link(self):
        s=(T/'LauncherSyncCenter.kt').read_text().split('openPanel.setOnClickListener',1)[1].split('pasteInvite.setOnClickListener',1)[0]
        self.assertIn('LauncherSyncPolicy.serverOrigin(serverInput.text.toString())',s)
        self.assertIn('Intent(Intent.ACTION_VIEW, Uri.parse("$origin/#sync"))',s)
        self.assertNotIn('invite.text',s)
    def test_open_and_manual(self):
        s=(T/'LauncherSyncCenter.kt').read_text()
        self.assertIn('LauncherSyncClient.read(activity)?.origin == origin',s)
        self.assertIn('checkServer.performClick()',s)
        self.assertIn('booleanArrayOf(false, false, false, false, false, false, false)',s)
        self.assertIn('setTitle("Enviar relatório agora?")',s)
        self.assertNotIn('postDelayed(',s)
        self.assertNotIn('startService(',s)
        for name in ('LauncherSyncCenter.kt','LauncherSyncPolicy.kt','LauncherSyncClient.kt'):
            self.assertEqual((T/name).read_bytes(),(A/name).read_bytes())
