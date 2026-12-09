import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher429(unittest.TestCase):
    def setUp(self): self.s=(L/'LauncherActivity.kt').read_text()
    def test_clean_home_and_clock(self):
        for marker in ('appSurface.addView(desktopClock', 'android.widget.TextClock', 'favorites.page() == 0 && names.clockVisible()', 'names.setClockVisible(checked)', 'bottom.addView(gestureHandle'):
            self.assertIn(marker,self.s + (L/'LauncherClockRenderer.kt').read_text())
        for marker in ('bottom.addView(desktopAdd','bottom.addView(desktopSettings','desktopEmptyAdd'):
            self.assertNotIn(marker,self.s)
    def test_settings_and_renaming(self):
        for marker in ('LauncherSettingsMenu.show(this, design', 'Renomear atalho','setNeutralButton("Restaurar")','names.set(component, value)','PopupWindow(activity)', 'if (app.component == ComponentName(this, LauncherActivity::class.java)) showLauncherSettings()'):
            self.assertIn(marker,self.s + (L/'LauncherShortcutEditor.kt').read_text() + (L/'LauncherContextPopup.kt').read_text())
        self.assertIn('"Configurações do launcher"',(L/'LauncherApps.kt').read_text())
        self.assertIn('prefs.edit().putBoolean("clock_visible", visible)',(L/'LauncherNames.kt').read_text())
    def test_drawer_drag_local(self):
        t=self.s.split('private fun startDirectDrag')[1].split('private fun finishDrawerDrag')[0]
        for marker in ('LocalDrag(app.component, area, root, directPage = favorites.page())','dragController.startTransport(drag, tile)','startDirectDrag(tile, app, Area.DRAWER)','showDrawer(false)'):
            self.assertIn(marker,t)
        self.assertNotIn('organizing = true',t)
        self.assertIn('Area.DRAWER -> appsByComponent.keys',self.s)
        self.assertIn('isTouchExplorationEnabled != true',self.s)
        self.assertIn('finishDrawerDrag(drag)',self.s)
    def test_dock_initial_only(self):
        d=(L/'LauncherDock.kt').read_text()
        self.assertIn('if (prefs.contains("dock")) return',d)
        self.assertIn('LauncherNamePolicy.seed(components(), false, candidates, MAX_DOCK)',d)
        self.assertIn('dock.seedIfUnconfigured(defaults)',self.s)
    def test_mirror_and_history(self):
        for p in L.glob('*.kt'): self.assertEqual(p.read_bytes(),(R/'tool/android/launcher_home'/p.name).read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release429,\n  _release428,'),2)
