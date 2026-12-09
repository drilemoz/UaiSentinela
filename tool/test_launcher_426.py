"""Sparse workspace integration contracts; real drag requires Android."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher426(unittest.TestCase):
    def test_migration_and_atomic_persistence(self):
        s=(L/'LauncherFavorites.kt').read_text()
        for marker in ('_cells_v1', 'LauncherCellPolicy.restore(components(index), stored, MAX_FAVORITES)', 'org.json.JSONObject.NULL', 'encode(next.filterNotNull())', 'writeSlots(edit, page(), next)', 'remove(cellsKey(count))', 'remove(cellsKey(count - 1))'):
            self.assertIn(marker,s)
        t=s.split('fun transfer(')[1].split('private fun encode')[0]
        self.assertEqual(t.count('edit.apply()'),1)
        self.assertIn('if (move) writeSlots(edit, source',t)
        self.assertIn('writeSlots(edit, target',t)
    def test_cell_drop_preserves_membership(self):
        s=(L/'LauncherCellPolicy.kt').read_text()
        for marker in ('target !in slots.indices', 'source < 0 && occupied != null', 'next[source] = occupied', 'next[target] = item','!seen.add(item)'):
            self.assertIn(marker,s)
    def test_only_desktop_uses_cells(self):
        s=(L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherAppsAdapter.kt').read_text()
        for marker in ('{ appearance.desktop && !drawer }, { gridColumns }','if (sparse) LauncherGridPolicy.paddedCount(cells.size, columns()) else items.size','if (sparse) cells.getOrNull(logicalPosition(position)) else items.getOrNull(position)', 'favorites.placeAt(drag.component, workspaceDropPosition', 'chooseCellApp(this@LauncherActivity.adapter.logicalPosition(position))', 'favorites.slots().getOrNull(position) == null'):
            self.assertIn(marker,s)
    def test_recycled_icons_invalidated(self):
        s=(L/'LauncherAppsAdapter.kt').read_text()
        for marker in ('icons.unbind(image)','image.setImageDrawable(null)','image.visibility = View.VISIBLE','tile.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO'):
            self.assertIn(marker,s)
    def test_mirrors_and_history(self):
        for f in L.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(R/'tool/android/launcher_home'/f.name).read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release426,\n  _release425,'),2)
