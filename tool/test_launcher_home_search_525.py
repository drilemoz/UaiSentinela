import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class HomeSearch525(unittest.TestCase):
    def test_defaults_and_saved_values(self):
        s=(L/'LauncherAppearance.kt').read_text()
        for k in ('iconSize','drawerIconSize','dockIconSize'):
            self.assertIn(f'val {k}: Int = 64',s)
        self.assertIn('prefs.getInt("iconSize", 64)',s)
        self.assertIn('integer("drawerIconSize", sizes, 64)',s)
        self.assertIn('integer("dockIconSize", LauncherGridPolicy.dockSizes, 64)',s)
        self.assertIn('prefs.getInt(key, fallback)',s)
    def test_search_and_store_actions(self):
        s=(L/'LauncherActivity.kt').read_text().split('homeSearchBar = LauncherHomeSearchBar.build',1)[1].split('homePanel.addView(homeSearchBar',1)[0] + (L/'LauncherHomeSearchBar.kt').read_text()
        for t in ('radius = 26','homeRecentSearch = true','showDrawer(true); setDrawerSearch(true)','HomeSearchGlyph(false','setCompoundDrawablesRelative','ImageButton','getApplicationIcon("com.android.vending")','HomeSearchGlyph(true','contentDescription = "Abrir Google Play Store"','setOnClickListener { onStore() }','::openPlayStore','dp(48)','homeExtras.getBoolean("search", true)'):
            self.assertIn(t,s)
        self.assertNotIn('button("Play Store")',s)
    def test_new_native_mirror(self):
        for name in ('HomeSearchGlyph.kt','LauncherAppearance.kt','LauncherActivity.kt'):
            self.assertEqual((L/name).read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/name).read_bytes())
    def test_release_card(self):
        s=(R/'lib/screens/app_info_screen_components.dart').read_text()
        self.assertRegex(s,r"const _release525 = _ReleaseCard\(\s+version: '1.0.525',\s+current: false,")
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('  _release525,\n  _release524,'),2)
