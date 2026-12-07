"""Contratos estáticos HOME 406; não substituem testes em dispositivo."""
import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
NATIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher406(unittest.TestCase):
    def test_favorites_private_ordered_and_bounded(self):
        source = (NATIVE/'LauncherFavorites.kt').read_text()
        for marker in ('Context.MODE_PRIVATE', 'JSONArray', 'ComponentName.unflattenFromString', 'flattenToString()', '.distinct().take(MAX_FAVORITES)', 'MAX_FAVORITES = 24', 'values.remove(component)', 'values.add(component)', '.apply()'):
            self.assertIn(marker, source)
    def test_drawer_navigation(self):
        source = (NATIVE/'LauncherActivity.kt').read_text()
        for marker in ('showDrawer(!drawer)', 'setOnItemLongClickListener', 'favorites.toggle(app.component)', 'favorites.components().mapNotNull', 'if (drawer) View.VISIBLE else View.GONE', 'hideSoftInputFromWindow', 'LauncherBackApi33.register', 'backCallback?.invoke()', 'Settings.ACTION_APPLICATION_DETAILS_SETTINGS'):
            self.assertIn(marker, source)
        self.assertIn('outState.putBoolean("drawer", drawer)', source)
        self.assertIn('if (intent.hasCategory(Intent.CATEGORY_HOME)) {\n            homeIntentSeen = true', source)
        self.assertIn('showDrawer(false)', source)
        api = (NATIVE/'LauncherBackApi33.kt').read_text()
        self.assertIn('registerOnBackInvokedCallback', api)
        self.assertIn('unregisterOnBackInvokedCallback', api)
    def test_bootstrap(self):
        mirror = ROOT/'tool/android/launcher_home'
        self.assertEqual(sorted(p.name for p in NATIVE.glob('*.kt')), sorted(p.name for p in mirror.glob('*.kt')))
        for p in NATIVE.glob('*.kt'):
            self.assertEqual(p.read_bytes(), (mirror/p.name).read_bytes())
