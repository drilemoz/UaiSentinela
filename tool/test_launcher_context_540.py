import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Context540(unittest.TestCase):
    def test_compact_menu(self):
        s=(L/'LauncherActivity.kt').read_text().split('private fun showAppActions(')[1].split('private fun hiddenApps')[0]
        self.assertIn('LauncherContextActions.build(actions',s)
        self.assertIn('editApp(app, organization)',s)
        s=(L/'LauncherContextActions.kt').read_text()
        for token in ['include("Desinstalar", "Desinstalar"','"Informações do app"','"Ocultar", LauncherContextMenu.Icon.VISIBILITY','Action("Editar"','edit(organization)','if (removeHome)','if (removeDock)']:
            self.assertIn(token,s)
        m=(L/'LauncherContextMenu.kt').read_text()
        for token in ['minimumHeight = dp(LauncherDesign.TOUCH_DP)','LauncherContextMenuPolicy.place','popup.isTouchable = !preview','close(); action.run()']:
            self.assertIn(token,m)
        for token in ['Opções do aplicativo','Versão indisponível','Fechar menu','quickActions']:
            self.assertNotIn(token,m)
    def test_search_during_gestures(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('if (loaded && active && (dockIconAt(x, y) != null ||',a)
        search=a.split('override fun onTextChanged')[1].split('override fun afterTextChanged')[0]
        self.assertIn('appActionsPopup != null || localDrag != null',search)
        self.assertIn('drawerGeometryDirty = true',search)
        self.assertIn('if (horizontalDrawer() || searchExpanded) grid.setSelection(0)',a)
    def test_mirrors(self):
        for n in ['LauncherActivity.kt','LauncherContextMenu.kt','LauncherContextMenuPolicy.kt']:
            self.assertEqual((L/n).read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/n).read_bytes())
