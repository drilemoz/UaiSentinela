import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class HomeDrawer555(unittest.TestCase):
    def test_catalog_owner(self):
        a=(L/'LauncherActivity.kt').read_text(); d=(L/'LauncherDrawerController.kt').read_text()
        self.assertNotIn('private var drawerEntries',a)
        self.assertNotIn('private var recentInstalled',a)
        self.assertIn('drawerController.replaceCatalog(displayed)',a)
        self.assertIn('adapter.submitDrawer(filtered, results.page)',a)
        self.assertNotIn('import android.',d)
    def test_home_owner(self):
        a=(L/'LauncherActivity.kt').read_text(); h=(L/'LauncherHomePages.kt').read_text()
        self.assertIn('LauncherHomePages.render(',a)
        self.assertIn('externalWidget.setPage(favorites.page(), favorites.pageCount())',a)
        self.assertIn('if (drawer) {\n            pageBar.visibility = View.GONE',h)
        self.assertNotIn('getSharedPreferences',h)
        self.assertNotIn('selectPage(',h)
    def test_mirror(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
