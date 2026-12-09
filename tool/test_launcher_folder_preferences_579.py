import unittest
from pathlib import Path
L = Path(__file__).resolve().parent/'android/launcher_home'
class FolderPreferences579(unittest.TestCase):
    def test_no_folder_search(self):
        s=(L/'LauncherAppNamesDialog.kt').read_text()
        self.assertIn('if (folderSurface) null else ui.searchField',s)
        self.assertIn('if (folderSurface && folderGrid) 64 else 40',s)
        self.assertIn('LauncherFolderPreferencesPolicy.popupHeightDp',s)
        self.assertIn('else if (folderSurface) LauncherExpandedFolder.popup',s)
    def test_shared_preferences(self):
        d=(L/'LauncherDrawerFolders.kt').read_text(); h=(L/'LauncherFolderDialogs.kt').read_text(); a=(L/'LauncherActivity.kt').read_text()
        for s in [d,h]:
            self.assertIn('preferences.rows(folder,',s)
            self.assertIn('folderSurface = true',s)
        self.assertIn('folderPreferences.foldersFirst()',a)
        self.assertIn('folderPreferences.record(app.component.flattenToString())',a)
        self.assertIn('if (foldersFirst && (a.folder == null) != (b.folder == null))',d)
    def test_header_controls(self):
        s=(L/'LauncherSettingsMenu.kt').read_text(); v=(L/'LauncherHeaderIcons.kt').read_text()
        for k in ['BACK','SEARCH','HELP','CLOSE']:
            self.assertIn('LauncherHeaderIcons.Kind.'+k,s)
        self.assertLess(s.index('header.addView(back'),s.index('header.addView(searchToggle'))
        self.assertLess(s.index('header.addView(searchToggle'),s.index('header.addView(help'))
        self.assertLess(s.index('header.addView(help'),s.index('header.addView(close'))
        self.assertIn('if (selected == null) View.GONE',s)
        self.assertIn('Paint.ANTI_ALIAS_FLAG',v)
    def test_backup_no_usage(self):
        b=(L/'LauncherBackupPolicy.kt').read_text(); s=(L/'LauncherBackup.kt').read_text()
        self.assertIn('drawer_folders_first',b)
        self.assertIn('folderPrefKey.matches(key)',b)
        self.assertNotIn('folder_use_',b)
        self.assertIn('key.startsWith("folder_order:") -> Unit',s)
