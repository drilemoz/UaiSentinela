"""Static integration checks; pure Kotlin page-policy execution is separate."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher454(unittest.TestCase):
    def test_order_snapshot_and_selection(self):
        s=(L/'LauncherFavorites.kt').read_text()
        part=s.split('private fun applyPageOrder')[1].split('fun transfer')[0]
        self.assertLess(part.index('order.map'),part.index('prefs.edit()'))
        for marker in ['prefs.getString(LauncherPagePolicy.key(index), null)', 'prefs.getString(cellsKey(index), null)', 'edit.remove(LauncherPagePolicy.key(index)).remove(cellsKey(index))', 'LauncherPagePolicy.remapSelection(order, selected)', 'for (index in 1 until order.size)', '.apply()']:
            self.assertIn(marker,part)
    def test_safe_removal(self):
        s=(L/'LauncherFavorites.kt').read_text()
        self.assertIn('members.length() == 0 && (0 until cells.length()).all { cells.isNull(it) }',s)
        self.assertIn('LauncherPagePolicy.canRemove(index, count, isPageEmpty(index))',s)
        self.assertIn('canRemoveLast(count, empty) && page in 1 until count',(L/'LauncherPagePolicy.kt').read_text())
    def test_loop_backup_and_drawer_isolation(self):
        s=(L/'LauncherActivity.kt').read_text(); p=(L/'LauncherBackupPolicy.kt').read_text()
        self.assertIn('selectPage(LauncherPagePolicy.step(before, favorites.pageCount(), delta, favorites.loopPages()))',s)
        self.assertIn('"loop_pages", LauncherDrawerFolderPolicy.HOME_MIGRATION, "drawer_folders_first" -> value is Boolean',p)
        self.assertIn('prefs.getBoolean("loop_pages", false)',(L/'LauncherFavorites.kt').read_text())
    def test_menu_and_mirror(self):
        s=(L/'LauncherActivity.kt').read_text() + (L/'LauncherPageDialogs.kt').read_text()
        for marker in ['apps.take(3)', 'Página principal fixa (relógio)', 'Mover para a esquerda','Mover para a direita','Excluir página vazia','Rolagem circular', 'clockDrag != null']:
            self.assertIn(marker,s)
        for name in ['LauncherActivity.kt','LauncherFavorites.kt','LauncherPagePolicy.kt','LauncherBackupPolicy.kt']:
            self.assertEqual((L/name).read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/name).read_bytes())
