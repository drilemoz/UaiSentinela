import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Stability524(unittest.TestCase):
    def test_catalog_anchor_before_replacing_entries(self):
        source=(L/'LauncherActivity.kt').read_text()
        s=source.split('private fun refreshAppNames()')[1].split('private fun showAppNamesSettings()')[0]
        self.assertIn('loaded && drawer && !searchExpanded && rememberDrawer()',s)
        self.assertLess(s.index('saveDrawerPosition()'),s.index('drawerRestorePending = true'))
        self.assertLess(s.index('drawerGeometryDirty = true'),s.index('drawerController.replaceCatalog(displayed)'))
        self.assertIn('grid.requestLayout()',s)
    def test_recent_search_recreation(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('homeRecentSearch = searchExpanded && savedInstanceState?.getBoolean("homeRecentSearch") == true',s)
        self.assertIn('outState.putBoolean("homeRecentSearch", homeRecentSearch && searchExpanded)',s)
    def test_weather_retry_and_permission(self):
        s=(L/'LauncherWeatherCache.kt').read_text()
        self.assertIn('android.os.SystemClock.elapsedRealtime()',s)
        self.assertIn('LauncherWeatherPolicy.retryDue(lastAttempt, elapsed)',s)
        self.assertIn('lastAttempt = elapsed',s)
        self.assertNotIn('nextAttempt',s)
        self.assertIn('marker.isFile && locationAllowed() && json()',s)
        self.assertIn('!marker.isFile || !locationAllowed() || Thread.currentThread().isInterrupted',s)
    def test_native_mirrors_and_manifest(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
        self.assertEqual((R/'tool/AndroidManifest.xml').read_bytes(),(R/'android/app/src/main/AndroidManifest.xml').read_bytes())
    def test_release_cards_unique_and_current(self):
        import re
        s=(R/'lib/screens/app_info_screen_components.dart').read_text()
        ids=re.findall(r'^const (_release\w+) = _ReleaseCard\(',s,re.M)
        self.assertEqual(len(ids),len(set(ids)))
        self.assertRegex(s,r"const _release524 = _ReleaseCard\(\s+version: '1.0.524',\s+current: false,")
        p=(R/'lib/screens/app_info_history_panels.dart').read_text()
        self.assertEqual(p.count('  _release524,\n  _release523,'),2)
