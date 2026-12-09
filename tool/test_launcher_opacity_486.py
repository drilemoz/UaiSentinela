import unittest
from pathlib import Path
L=Path(__file__).resolve().parents[1]/'tool/android/launcher_home'
class Opacity486(unittest.TestCase):
    def test_preference_storage_and_backup(self):
        for key in ('homeTileOpacity','dockOpacity','drawerOpacity','folderOpacity'):
            a=(L/'LauncherAppearance.kt').read_text()
            self.assertIn(f'.putInt("{key}", {key})',a)
            self.assertIn(f'{key} = integer("{key}"',a)
            self.assertIn(f'"{key}" -> value in LauncherOpacityPolicy.',(L/'LauncherBackupPolicy.kt').read_text())
            self.assertIn(f'{key} = defaults.{key}',(L/'LauncherAppearanceScope.kt').read_text())
    def test_only_background_and_wallpaper(self):
        a=(L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherAppsAdapter.kt').read_text()
        for token in ('LauncherOpacityPolicy.drawerWallpaper(appearance.desktop, appearance.systemWallpaper, drawer, appearance.drawerOpacity)','LauncherOpacityPolicy.withOpacity(Color.BLACK, appearance.drawerOpacity)','else LauncherWallpaperPolicy.scrim(appearance.wallpaperShade)','if (!appearance.dockBackground) null else if (appearance.dockOpacity == 0) null','LauncherOpacityPolicy.homeColor(appearance.homeTileOpacity, wallpaperVisible, design.raised, app != null || folder != null, drawer)','if (tile.tag != tileColor)','drawerSettingsButton.setColorFilter(if (visible) Color.WHITE else design.text)'):
            self.assertIn(token,a)
        self.assertNotIn('tile.alpha =',a)
        self.assertNotIn('dockPanel.alpha =',a)
    def test_folder_only_and_staged_edit(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertEqual((L/'LauncherFolderDialogs.kt').read_text().count('backgroundOpacity = folderOpacity()'),1)
        self.assertIn('ui.style(dialog as AlertDialog, backgroundOpacity)',(L/'LauncherAppNamesDialog.kt').read_text())
        self.assertIn('LauncherOpacityPolicy.folderColor(design.surface, backgroundOpacity)',(L/'LauncherSettingsUi.kt').read_text())
        d=(L/'LauncherAppearanceDialog.kt').read_text()
        self.assertIn('dockOpacity.isEnabled = dock.isChecked && dockBackground.isChecked',d)
        self.assertIn('drawerOpacity.isEnabled = current.desktop && current.systemWallpaper',d)
        self.assertIn('onSave(read())',d)
