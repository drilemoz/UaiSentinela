"""Static checks for shared pickers; runtime UI requires Android."""
import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class Pickers477(unittest.TestCase):
    def test_draft_selection_not_filter_position(self):
        s=(L/'LauncherAppNamesDialog.kt').read_text()
        for t in ('linkedMapOf<String, Item>()','selected.containsKey(row.key)','selected.size < capacity','onConfirm(selected.values.toList())','LauncherDrawerPolicy.filter(indexed, query)','loader.destroy()'):
            self.assertIn(t,s)
        self.assertNotIn('selected.clear()',s)
        self.assertNotIn('packageName',s)
    def test_cell_and_folder_reuse(self):
        s=(L/'LauncherActivity.kt').read_text()
        for start,end in [('chooseCellApp','showDesktopActions'),('chooseFolderApp','manageFolder')]:
            part=s.split('private fun '+start+'(')[1].split('private fun '+end+'(')[0] if start == 'chooseCellApp' else (L/'LauncherFolderDialogs.kt').read_text().split('private fun chooseFolderApp(')[1].split('fun manageFolder(')[0]
            self.assertIn('LauncherAppNamesDialog.show',part)
            self.assertNotIn('.setItems(',part)
        s=(L/'LauncherFolderDialogs.kt').read_text()
        self.assertIn('folders.remove(id, row.key)',s)
        self.assertIn('app?.label ?: "Aplicativo indisponível"',s)
    def test_widget_cache_identity(self):
        s=(L/'LauncherWidgetPickerAdapter.kt').read_text()
        for t in ('val sourceIndex = visible[position]','cache.get(sourceIndex)','cache.put(sourceIndex, result)','visible.getOrNull(position)','it.token === token'):
            self.assertIn(t,s)
        self.assertNotIn('cache.put(position, result)',s)
    def test_widget_click_uses_filtered_provider(self):
        s=(L/'LauncherExternalWidget.kt').read_text().split('private fun pick()')[1].split('private fun add(')[0]
        for t in ('adapter.filter','adapter.providerAt(index)','dialog.dismiss(); add(provider)','adapter.close()','Nenhum widget encontrado'):
            self.assertIn(t,s)
        self.assertNotIn('allocateAppWidgetId',s)
