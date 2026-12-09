import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]; L=R/'tool/android/launcher_home'; A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class IconOverride496(unittest.TestCase):
    def test_menu_and_result(self):
        a=(L/'LauncherActivity.kt').read_text()+(L/'LauncherIconEditor.kt').read_text()
        for text in ['Personalizar ícone','ACTION_OPEN_DOCUMENT','setType("image/*")','pendingIconImage','iconOverrides.decode(uri)','iconOverrides.install(target, bytes)','ticket == iconEditGeneration','icons.clear()','Restaurar padrão do launcher','originalIcons = true']:
            self.assertIn(text,a)
        self.assertIn('uri.scheme == "content"',a)
    def test_local_storage_and_fallback(self):
        s=(L/'LauncherIconOverrides.kt').read_text(); i=(L/'LauncherIcons.kt').read_text()
        for text in ['ImageDecoder.ALLOCATOR_SOFTWARE','decoder.setTargetSize','AtomicFile','SHA-256','MAX_IMAGE_BYTES','app.filesDir']:
            self.assertIn(text,s)
        for text in ['overrides.image(component','individualPacks','custom ?:','raster(original(component))']:
            self.assertIn(text,i)
        self.assertIn('individual = !originalIcons',(L/'LauncherAppNamesDialog.kt').read_text())
    def test_backup_and_mirror(self):
        s=(L/'LauncherBackupPolicy.kt').read_text()
        self.assertIn('LauncherIconOverridePolicy.validKey(key)',s)
        self.assertIn('LauncherIconOverridePolicy.valid(value)',s)
        for p in L.glob('*.kt'): self.assertEqual(p.read_bytes(),(A/p.name).read_bytes())
