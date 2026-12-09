from pathlib import Path
import unittest
L=Path(__file__).resolve().parent/'android/launcher_home'
class WidgetGrid489(unittest.TestCase):
    def test_journal_and_explicit_choice(self):
        s=(L/'LauncherExternalWidget.kt').read_text()
        s += (L/'LauncherExternalWidgetJournal.kt').read_text()
        for x in ('json.optJSONObject("cell")','put("schema", 4)','Posicionar nas células da HOME','state.placeCell(id, sourcePage, cell)','cell !in availableCells(id,w,h)','state.placeCell(id, page, null)'):
            self.assertIn(x,s)
    def test_grid_and_fallback(self):
        s=(L/'LauncherExternalWidget.kt').read_text()
        for x in ('LauncherWidgetGridPolicy.resolve(occupiedSlots()', 'LauncherWidgetGridPolicy.rectangle(cells, visible, viewport)', 'gridRejected.add(id)', 'if (fallback) applyPageVisibility()', 'wrapper.parent !== target','target.isLayoutRequested'):
            self.assertIn(x,s)
        self.assertNotIn('host.deleteAppWidgetId',s.split('private fun applyPageVisibility()')[1].split('private fun pageLabel')[0])
    def test_grid_surface_respects_clock(self):
        a=(L/'LauncherActivity.kt').read_text(); c=(L/'LauncherClockSurface.kt').read_text()
        for x in ('externalWidget.attachGrid(grid, widgetCells','favorites.slots().mapIndexedNotNull','!externalWidget.hasVisibleWidgets()','externalWidget.refreshGrid()'):
            self.assertIn(x,a)
        self.assertIn('widgets?.measure(exact(g.width), exact(g.height))',c)
        self.assertIn('widgets?.layout(g.left, g.top, g.left + g.width, g.top + g.height)',c)
