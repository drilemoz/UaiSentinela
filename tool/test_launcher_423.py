"""Workspace structure and explicit selection contracts; device UI still pending."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher423(unittest.TestCase):
    def test_workspace_overlay(self):
        s=(L/'LauncherActivity.kt').read_text()
        for marker in ('appSurface.addView(grid, android.widget.FrameLayout.LayoutParams(-1, -1))','appSurface.addView(desktopEmpty','appearance.desktop && !drawer && !organizing && adapter.items.isEmpty()', 'desktopEmptyAdd.visibility = if (loaded) View.VISIBLE else View.GONE', 'renderDesktopEmpty()'):
            self.assertIn(marker,s)
    def test_flat_navigation(self):
        s=(L/'LauncherActivity.kt').read_text()
        for marker in ('desktopButton("+", "Adicionar aplicativos à página")','desktopButton("⚙", "Configurações da tela inicial")','desktopAdd.visibility = if (appearance.desktop && !drawer)', 'appearance.desktop) "▦"','pageBar.gravity = Gravity.CENTER','stateListAnimator = null','outlined = !appearance.desktop'):
            self.assertIn(marker,s)
    def test_explicit_selection(self):
        s=(L/'LauncherActivity.kt').read_text().split('private fun showAddApps()')[1].split('private fun renderPages()')[0]
        for marker in ('apps.filter { it.component !in existing }','LauncherWorkspacePolicy.remaining','selected.size < capacity','setItemChecked(index, false)','setNegativeButton("Cancelar", null)','setPositiveButton("Adicionar")','if (page == favorites.page())','LauncherWorkspacePolicy.additions','favorites.place(it, null)'):
            self.assertIn(marker,s)
        self.assertNotIn('favorites.toggle',s)
        self.assertLess(s.index('setPositiveButton("Adicionar")'),s.index('favorites.place'))
    def test_context_preserves_actions(self):
        s=(L/'LauncherActivity.kt').read_text()
        for marker in ('showDesktopActions()','externalWidget.manage()','folderNameDialog()','managePages()','showLauncherSettings()','setOrganizing(true)'):
            self.assertIn(marker,s)
    def test_policy_and_mirrors(self):
        p=(L/'LauncherWorkspacePolicy.kt').read_text()
        for marker in ('distinct()', 'it !in existing && it in available', 'take(remaining(existing.size, limit))'):
            self.assertIn(marker,p)
        for f in L.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(R/'tool/android/launcher_home'/f.name).read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release423,\n  _release422,'),2)
