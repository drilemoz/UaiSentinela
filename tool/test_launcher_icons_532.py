import re
import unittest
from pathlib import Path
import xml.etree.ElementTree as ET
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
D=R/'tool/android/launcher/drawable'
A=R/'android/app/src/main/res/drawable'
class Icons532(unittest.TestCase):
    def test_module_vectors_unique_and_mirrored(self):
        names=re.findall(r'-> R.drawable.(ic_module_\w+)',(L/'LauncherApps.kt').read_text())
        self.assertEqual(len(set(names)),17)
        for name in names+['ic_module_placeholder']:
            f=D/(name+'.xml')
            self.assertEqual(f.read_bytes(),(A/f.name).read_bytes())
            tree=ET.parse(f)
            self.assertEqual(tree.getroot().tag,'vector')
            self.assertEqual(len(tree.findall('path')),2)
    def test_pending_bind_and_queue(self):
        s=(L/'LauncherIcons.kt').read_text()
        for marker in ('(old.ready || old.pending)', 'token.pending = true', 'finally { token.pending = false }', 'fun dropped()', 'pool.queue.poll()', 'R.drawable.ic_module_placeholder'):
            self.assertIn(marker,s)
        self.assertNotIn('view.setImageDrawable(null)',s)
        self.assertIn('token.cancelled || target.get()?.tag !== token',s)
    def test_bounded_warm_capacity_and_overrides(self):
        s=(L/'LauncherMemoryPolicy.kt').read_text()
        self.assertIn('WARM_BATCH_LIMIT = 48',s)
        self.assertIn('minOf(WARM_BATCH_LIMIT, warmCapacity(budget, pixels))',s)
        self.assertIn('useLocalModuleIcon(individual, overrides.get(component), iconPack)',(L/'LauncherIcons.kt').read_text())
