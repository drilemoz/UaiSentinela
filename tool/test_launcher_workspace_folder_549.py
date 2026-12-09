import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class WorkspaceFolder549(unittest.TestCase):
    def test_storage_transaction(self):
        s=(L/'LauncherFolders.kt').read_text()
        for method in ('createOnWorkspace','addFromWorkspace'):
            body=s.split('fun '+method)[1].split('\n    fun ')[0]
            self.assertIn('prefs.edit().putString("folders", encode(next))',body)
            self.assertIn('favorites.writeSlots(edit, page,',body)
            self.assertEqual(body.count('edit.apply()'),1)
            self.assertIn('favorites.slots(page) ==',body)
        self.assertIn('for (page in 0 until favorites.pageCount())',s.split('fun delete')[1])
    def test_folder_grid_identity(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('tile.boundFolderId = folder?.id',(L/'LauncherAppsAdapter.kt').read_text())
        self.assertIn('adapter.boundFolder(grid, tile, position)',s)
        self.assertIn('adapter.cellFolders.none { it != null }',s)
        self.assertIn('folders.all().filterNot { it.id in placed }',s)
    def test_hover_and_drop(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('workspaceFolderHover.confirmed(workspaceFolderTarget(drag, point)',s)
        self.assertIn('grouping.position == position',s)
        self.assertIn('folders.createOnWorkspace',s)
        self.assertIn('folders.addFromWorkspace',s)
        self.assertIn('DragEvent.ACTION_DRAG_EXITED -> workspaceFolderHover.clear()',s)
        self.assertIn('drag.area != Area.FAVORITES',s)
    def test_preview_unbind(self):
        s=(L/'LauncherWorkspaceFolderPreview.kt').read_text()
        self.assertIn('icons.unbind',s)
        self.assertIn('LauncherFolderPolicy.preview(folder.members)',s)
        self.assertIn('icons.bind(image, component, mini)',s)
