from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home/LauncherSyncCenter.kt'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherSyncCenter.kt'
class Pairing468(unittest.TestCase):
    def test_explicit_paste(self):
        s=T.read_text(); part=s.split('pasteInvite.setOnClickListener',1)[1].split('pair.setOnClickListener',1)[0]
        self.assertEqual(s.count('primaryClip'),1)
        self.assertIn('ClipboardManager',part); self.assertIn('validCode',part); self.assertIn('invite.setText(code)',part)
        self.assertNotIn('performClick',part); self.assertNotIn('LauncherSyncClient.pair',part)
        self.assertIn('clearInvite.setOnClickListener { invite.text.clear()',part)
    def test_direct_route_and_mirror(self):
        s=T.read_text(); self.assertIn('Uri.parse("$origin/#sync")',s); self.assertIn('credencial técnica de 90 dias',s);self.assertEqual(T.read_bytes(),A.read_bytes())
