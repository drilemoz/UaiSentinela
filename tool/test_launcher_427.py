"""Folder drop and direct picker integration; Android event delivery needs device tests."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher427(unittest.TestCase):
    def setUp(self):
        self.s=(L/'LauncherActivity.kt').read_text()
    def test_folder_targets_visible_only_in_home(self):
        for x in ('folderStrip.visibility = if (drawer || (values.isEmpty() && !organizing))', 'if (!drawer && organizing && folders.all().size < LauncherFolderPolicy.MAX_FOLDERS)', 'handleFolderDrop(view, event, folder.id)', 'handleFolderDrop(view, event, null)'):
            self.assertIn(x,self.s)
    def test_drag_validates_local_source_and_copies(self):
        t=self.s.split('private fun handleFolderDrop(')[1].split('private fun folderNameDialog(')[0]
        for x in ('event.localState as? LocalDrag ?: return false','drag !== localDrag || !organizing || drawer','appsByComponent[drag.component] ?: return false','drag.component !in origin','folders.add(folderId, drag.component)','ACTION_DRAG_ENDED','target.alpha = 1f'):
            self.assertIn(x,t)
        for x in ('favorites.toggle','dock.toggle','favorites.place','dock.place'):
            self.assertNotIn(x,t)
    def test_creation_requires_confirmation(self):
        t=self.s.split('private fun handleFolderDrop(')[1].split('private fun folderNameDialog(')[0] + (L/'LauncherFolderDialogs.kt').read_text()
        for x in ('handler.post','folderNameDialog(app = app)','setNegativeButton("Cancelar", null)','setPositiveButton("Salvar", null)','app.component !in appsByComponent','folders.create(name, app?.component)'):
            self.assertIn(x,t)
    def test_direct_pickers(self):
        for x in ('chooseDockApp()', 'app.component !in dock.components()', 'dock.place(app.component, null)', 'chooseFolderApp(id)', 'it.component.flattenToString() !in folder.members', 'folders.add(id, app.component)'):
            self.assertIn(x,self.s + (L/'LauncherFolderDialogs.kt').read_text())
    def test_mirror_and_history(self):
        self.assertEqual((L/'LauncherActivity.kt').read_bytes(),(R/'tool/android/launcher_home/LauncherActivity.kt').read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release427,\n  _release426,'),2)
