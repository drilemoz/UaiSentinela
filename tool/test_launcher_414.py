"""Static folder integration contracts; Android interactions need device testing."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
N = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher414(unittest.TestCase):
    def test_independent_storage(self):
        s = (N/'LauncherFolders.kt').read_text()
        for x in ('Context.MODE_PRIVATE','getString("folders"','putString("folders"','ComponentName.unflattenFromString','distinct().take(LauncherFolderPolicy.MAX_MEMBERS)','UUID.randomUUID()', 'LauncherFolderPolicy.create', 'LauncherFolderPolicy.rename','LauncherFolderPolicy.add','LauncherFolderPolicy.delete'):
            self.assertIn(x,s)
        for x in ('putString("favorites"','putString("dock"','.clear()'):
            self.assertNotIn(x,s)
    def test_bounds_and_identity(self):
        s = (N/'LauncherFolderPolicy.kt').read_text()
        for x in ('MAX_FOLDERS = 12','MAX_MEMBERS = 24','MAX_NAME = 32','it.name.equals(clean, true)','member in folder.members','folder.members.size >= MAX_MEMBERS','it.copy(members =','folders.filterNot'):
            self.assertIn(x,s)
    def test_home_and_menu(self):
        s = (N/'LauncherActivity.kt').read_text()
        for x in ('folders = LauncherFolders(this)','folderStrip = android.widget.HorizontalScrollView','workspace.addView(folderStrip','if (drawer) emptyList() else folders.all()','renderFolders()','actions.add("Adicionar à pasta"','7 -> folderNameDialog()','setOnLongClickListener { manageFolder(folder.id); true }'):
            self.assertIn(x,s)
    def test_folder_dialogs_and_launch(self):
        s = (N/'LauncherActivity.kt').read_text()
        controller = (N/'LauncherFolderDialogs.kt').read_text()
        for x in ('InputFilter.LengthFilter','dialog.setOnShowListener','folders.rename(existing.id, name)','folders.add(values[which].id, app.component)','folders.remove(id, row.key)','folders.move(id, -1)','folders.move(id, 1)','setPositiveButton("Excluir")','folders.delete(id)','appsByComponent[it]','else launchExternalApp(app)'):
            self.assertIn(x,controller if x != 'else launchExternalApp(app)' else s)
        f=controller
        self.assertNotIn('favorites.toggle', f)
        self.assertNotIn('dock.toggle', f)
    def test_mirrors(self):
        for p in N.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'tool/android/launcher_home'/p.name).read_bytes())
