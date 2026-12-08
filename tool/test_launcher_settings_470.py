"""Static UI wiring checks; not a build or runtime Android test."""
from pathlib import Path
import re
import unittest
ROOT = Path(__file__).resolve().parents[1]
NATIVE = ROOT / 'tool/android/launcher_home'
ACTIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'

class LauncherSettings470(unittest.TestCase):
    def test_native_mirrors(self):
        for name in ('LauncherSettingsUi.kt', 'LauncherSettingsMenu.kt', 'LauncherSettingsSearch.kt'):
            self.assertEqual((NATIVE/name).read_bytes(), (ACTIVE/name).read_bytes())
    def test_all_routes_preserved(self):
        activity = (NATIVE/'LauncherActivity.kt').read_text()
        block = activity.split('private fun showLauncherSettings()')[1].split('private data class HomeStatus')[0]
        groups = block.split('val groups = listOf(')[1].split('fun dispatch')[0]
        ids = [int(x) for group in re.findall(r'to listOf\(([^)]+)\)', groups) for x in group.split(',')]
        self.assertEqual(sorted(ids), list(range(27)))
        self.assertEqual(sorted(map(int, re.findall(r'\b(\d+) ->', block))), list(range(27)))
        menu = (NATIVE/'LauncherSettingsMenu.kt').read_text()
        self.assertIn('dialog.dismiss(); dispatch(id)', menu)
        self.assertNotIn('.setItems(', menu)
    def test_search_and_help_wiring(self):
        menu = (NATIVE/'LauncherSettingsMenu.kt').read_text()
        for marker in ('search.addTextChangedListener', 'LauncherSettingsSearch.matches', 'selectedGroup = null', 'search.text.clear()', 'Nenhuma opção encontrada', 'ui.help(', 'ScrollView(ui.context)'):
            self.assertIn(marker, menu)
        self.assertIn('LauncherDrawerPolicy.filter', (NATIVE/'LauncherSettingsSearch.kt').read_text())
    def test_appearance_and_accessibility_contract(self):
        ui = (NATIVE/'LauncherSettingsUi.kt').read_text()
        for marker in ('design.dark', 'design.primary', 'design.surface', 'design.raised', 'design.interactive', 'design.text', 'dp(48)', 'contentDescription', 'SOFT_INPUT_ADJUST_RESIZE'):
            self.assertIn(marker, ui)
        self.assertNotIn('getSharedPreferences', ui)
    def test_bootstrap_preserves_native_sources(self):
        self.assertIn('launcher_home/"*.kt', (ROOT/'tool/bootstrap_android.sh').read_text())
