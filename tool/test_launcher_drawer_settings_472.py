"""Static drawer editor contracts; Android rendering is not exercised."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class DrawerSettings472(unittest.TestCase):
    def test_dedicated_route_and_shortcut(self):
        s=(L/'LauncherActivity.kt').read_text()
        for token in ('"Gaveta de aplicativos" to listOf(23, 28, 31, 32)', '23 -> showDrawerSettings()', 'LauncherHeaderIcons.button(this, design, LauncherHeaderIcons.Kind.SETTINGS, "Configurações da gaveta") { showDrawerSettings() }', 'drawerSettingsButton.visibility = if (drawer) View.VISIBLE else View.GONE', 'LauncherAppearanceScope.Scope.DRAWER'):
            self.assertIn(token,s)
        self.assertEqual(s.count('LauncherAppearanceScope.Scope.DRAWER'),1)
    def test_mode_dependencies_without_discarding_values(self):
        s=(L/'LauncherAppearanceDialog.kt').read_text().split('private fun drawer(')[1].split('private fun dock(')[0]
        for token in ('Grade vertical', 'Grade horizontal por páginas', 'Lista vertical', 'mode.onItemSelectedListener', 'drawer.isEnabled = grid; drawerRows.isEnabled = grid', 'val grid = selected != "list"', 'drawerColumns = columns[drawer.selectedItemPosition]', 'drawerRows = rows[drawerRows.selectedItemPosition]', 'drawerTransition = LauncherGridPolicy.transitions[transition.selectedItemPosition]'):
            self.assertIn(token,s)
        self.assertNotIn('drawer.setSelection',s)
        self.assertNotIn('drawerRows.setSelection',s)
        self.assertNotIn('.save(',s)
    def test_existing_search_still_connected(self):
        s=(L/'LauncherActivity.kt').read_text()
        for token in ('drawerController.results(', 'showDrawerIndex()', 'drawerIndex.isEnabled = adapter.items.isNotEmpty()'):
            self.assertIn(token,s)
        self.assertIn('Como pesquisar aplicativos',(L/'LauncherAppearanceDialog.kt').read_text())
    def test_no_new_permissions_or_prefs_in_editor(self):
        s=(L/'LauncherAppearanceDialog.kt').read_text()
        self.assertNotIn('getSharedPreferences',s)
        self.assertNotIn('requestPermissions',s)
