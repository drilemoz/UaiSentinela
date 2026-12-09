import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class DrawerFolders565(unittest.TestCase):
    def test_projection_after_hidden_before_page(self):
        d=(L/'LauncherDrawerController.kt').read_text()
        self.assertLess(d.index('complete.filterNot { key(it) in hidden }'),d.index('group(visible)'))
        self.assertLess(d.index('group(visible)'),d.index('LauncherGridPolicy.pageCount(filtered.size'))
        self.assertIn('query.isBlank() && !recent',d)
    def test_folder_not_launch_target(self):
        a=(L/'LauncherActivity.kt').read_text(); grid=(L/'LauncherAppsAdapter.kt').read_text()
        self.assertIn('if (drawer) openDrawerFolder(folder.id)',a)
        self.assertIn('if (app.folder != null) return',a)
        self.assertIn('items.getOrNull(position)?.takeIf { it.folder == null }',grid)
        self.assertIn('val folder = folderAt(position)',grid)
    def test_group_all_internal_and_keep_store(self):
        d=(L/'LauncherDrawerFolders.kt').read_text(); p=(L/'LauncherDrawerFolderPolicy.kt').read_text()
        self.assertIn('it.module != null || it.component.packageName == packageName',d)
        self.assertIn('claimed.addAll(sentinela)',p)
        self.assertIn('it in available && it !in claimed',p)
        self.assertNotIn('getSharedPreferences',d+p)
    def test_mirrors(self):
        for path in L.glob('*.kt'):
            self.assertEqual(path.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/path.name).read_bytes())
