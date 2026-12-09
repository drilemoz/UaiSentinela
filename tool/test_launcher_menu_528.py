import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Menu528(unittest.TestCase):
    def setUp(self): self.s=(L/'LauncherActivity.kt').read_text()
    def test_hidden_only_drawer(self):
        d=(L/'LauncherDrawerController.kt').read_text()
        self.assertEqual(d.count('filterNot { key(it) in hidden }'),2)
        home=self.s.split('private fun filterApps()')[1].split('private fun renderDesktopClock()')[0]
        self.assertIn('if (key == marker) LauncherApp(marker, builtIn.name, folder = builtIn) else appsByComponent[key]',home)
        self.assertIn('filterNot { it.component.flattenToString() in hidden }',(L/'LauncherSentinelaHome.kt').read_text())
        for x in ('showHiddenApps()', 'putStringSet("hidden_apps"', 'setNeutralButton("Mostrar todos")', '31 -> showHiddenApps()'):
            self.assertIn(x,self.s)
    def test_new_menu_and_removal(self):
        for x in ('PopupWindow(activity)','menu.show(popup, root, anchor, compactActions, preview)','favorites.remove(app.component)','favorites.page() == actionPage','Ocultar da gaveta'):
            self.assertIn(x,self.s + (L/'LauncherContextPopup.kt').read_text())
        self.assertNotIn('android.widget.PopupMenu(ui.popupContext, anchor)',self.s)
        f=(L/'LauncherFavorites.kt').read_text().split('fun remove(component: ComponentName)')[1].split('fun toggle(')[0]
        self.assertIn('filterNot { it == component }',f)
        self.assertNotIn('toggle(',f)
    def test_hold_fallback(self):
        for x in ('handler.postDelayed(fallbackHold, ViewConfiguration.getLongPressTimeout().toLong())','pendingAppPress == null && validAppPress(press)','handler.removeCallbacks(fallbackHold)','else if (organizing) beginOrganizationDrag(tile, it, press.area)','iconGesture.ownsStream || pendingAppPress != null'):
            self.assertIn(x,self.s)
    def test_mirrors(self):
        for n in ('LauncherActivity.kt','LauncherFavorites.kt'):
            self.assertEqual((L/n).read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/n).read_bytes())
