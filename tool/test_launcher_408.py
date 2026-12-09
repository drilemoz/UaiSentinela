"""Static appearance contracts; device behavior still needs Android validation."""
import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
NATIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher408(unittest.TestCase):
    def test_preferences_separate_and_validated(self):
        s = (NATIVE/'LauncherAppearance.kt').read_text()
        for marker in ('"launcher_appearance"', 'Context.MODE_PRIVATE', 'LauncherGridPolicy.sizes', 'listOf(0, 3, 4, 5, 6)', 'it in sizes', 'it in columns', 'it in themes'):
            self.assertIn(marker, s)
        self.assertNotIn('"launcher_home"', s)
        self.assertNotIn('.clear()', s)
    def test_theme_inheritance(self):
        s = (NATIVE/'LauncherDesign.kt').read_text()
        self.assertIn('SharedAppearancePolicy.dark(settings?.optString("theme"), systemDark)', s)
        self.assertNotIn('appearance.theme', s)
        self.assertIn('appearance_settings.json', s)
    def test_settings_save_cancel_and_restore(self):
        s = (NATIVE/'LauncherAppearanceDialog.kt').read_text()
        for marker in ('setPositiveButton("Salvar")', 'setNegativeButton("Cancelar", null)', 'onSave(LauncherAppearance())', 'ScrollView(ui.context)', 'favoritos e atalhos do dock serão preservados'):
            self.assertIn(marker, s)
        self.assertNotIn('dock.clear()', s)
        self.assertNotIn('favorites.clear()', s)
    def test_applied_to_home_and_drawer(self):
        s = (NATIVE/'LauncherActivity.kt').read_text() + '\n' + (NATIVE/'LauncherAppsAdapter.kt').read_text() + '\n' + (NATIVE/'LauncherDockRenderer.kt').read_text()
        for marker in ('if (drawer) appearance.drawerColumns else appearance.homeColumns', 'LauncherGridPolicy.columns', 'grid.addOnLayoutChangeListener', 'dp(tileIconSize())', 'LauncherGridPolicy.dockSize(appearance.dockIconSize, appearance.iconSize)', 'drawer || appearance.showLabels', 'tile.contentDescription = app.label', 'appearance.dockLabels', 'appearance.dockBackground', 'drawer || !appearance.showDock', 'if (!batteryVisible()) return', 'next.save(this); recreate()', 'nextAppearance != appearance'):
            self.assertIn(marker, s)
    def test_mirrors(self):
        for f in NATIVE.glob('*.kt'):
            self.assertEqual(f.read_bytes(), (ROOT/'tool/android/launcher_home'/f.name).read_bytes())
