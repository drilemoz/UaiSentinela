import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class Folders497(unittest.TestCase):
    def test_preview_uses_shared_loader_and_bounded_keys(self):
        s=(L/'LauncherActivity.kt').read_text().split('private fun renderFolders()')[1].split('private fun handleFolderDrop')[0]
        for token in ('LauncherFolderPolicy.preview(folder.members)', 'icons.bind(image, component, dp(19))', 'row * 2 + column', 'setOnDragListener', 'setOnLongClickListener', 'folder.members.size'):
            self.assertIn(token,s)
        self.assertNotIn('LauncherIcons(',s)
    def test_shared_picker_grid_preserves_search_and_list(self):
        s=(L/'LauncherAppNamesDialog.kt').read_text()
        for token in ('folderGrid: Boolean = false', 'if (folderGrid || folderSurface) rows else rows.sortedWith', 'numColumns = folderColumns', 'LauncherDrawerPolicy.filter(indexed, query)', 'ValueAnimator.areAnimatorsEnabled()', 'root.animate().cancel(); loader.destroy()', 'dialog.dismiss(); onConfirm(listOf(row))'):
            self.assertIn(token,s)
        a=(L/'LauncherFolderDialogs.kt').read_text()
        self.assertIn('folderGrid = asGrid',a)
        self.assertIn('openFolder(id, asGrid = false)',a)
    def test_stale_reorder_guard(self):
        s=(L/'LauncherFolderPolicy.kt').read_text()
        self.assertIn('folder.members != expected',s)
        self.assertIn('position !in expected.indices',s)
        self.assertIn('members.take(4)',s)
        a=(L/'LauncherFolderDialogs.kt').read_text()
        self.assertIn('folders.reorder(id, folder.members, row.key, positions[choice])',a)
        f=(L/'LauncherFolders.kt').read_text()
        self.assertIn('save(LauncherFolderPolicy.reorder(all(), id, expected, member, position))',f)
