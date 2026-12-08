import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Menu528(unittest.TestCase):
    def setUp(self): self.s=(L/'LauncherActivity.kt').read_text()
    def test_hidden_only_drawer(self):
        d=self.s.split('private fun filterDrawer()')[1].split('private fun showDrawerIndex()')[0]
        self.assertEqual(d.count('filterNot { it.component.flattenToString() in hidden }'),2)
        home=self.s.split('private fun filterApps()')[1].split('private fun renderDesktopClock()')[0]
        self.assertNotIn('hiddenApps()',home)
        for x in ('showHiddenApps()', 'putStringSet("hidden_apps"', 'setNeutralButton("Mostrar todos")', '31 -> showHiddenApps()'):
            self.assertIn(x,self.s)
    def test_new_menu_and_removal(self):
        for x in ('android.widget.PopupWindow(panel','popup.showAsDropDown(anchor','popup.dismiss(); action(); filterApps()','favorites.remove(app.component)','favorites.page() == actionPage','Ocultar da gaveta'):
            self.assertIn(x,self.s)
        self.assertNotIn('android.widget.PopupMenu(ui.popupContext, anchor)',self.s)
        f=(L/'LauncherFavorites.kt').read_text().split('fun remove(component: ComponentName)')[1].split('fun toggle(')[0]
        self.assertIn('filterNot { it == component }',f)
        self.assertNotIn('toggle(',f)
    def test_hold_fallback(self):
        for x in ('handler.postDelayed(fallbackHold, ViewConfiguration.getLongPressTimeout().toLong())','pendingAppPress == null && validAppPress(press)','handler.removeCallbacks(fallbackHold)','else if (organizing) beginOrganizationDrag(tile, it, Area.FAVORITES)','fallbackPress != null || pendingAppPress != null'):
            self.assertIn(x,self.s)
    def test_mirrors(self):
        for n in ('LauncherActivity.kt','LauncherFavorites.kt'):
            self.assertEqual((L/n).read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/n).read_bytes())
