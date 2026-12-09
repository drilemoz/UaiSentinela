from pathlib import Path
import unittest
L=Path(__file__).resolve().parent/'android/launcher_home'
class WidgetPlacement488(unittest.TestCase):
    def setUp(self):
        self.s=(L/'LauncherExternalWidget.kt').read_text()
    def test_schema_preserves_legacy_defaults(self):
        self.s += (L/'LauncherExternalWidgetJournal.kt').read_text()
        for x in ('json.optInt("page", Policy.ALL_PAGES)', 'json.optInt("widthPercent", 100)', 'json.optString("alignment", "center")', 'require(json.getInt("schema") in 2..4)', 'put("schema", 4)', 'put("page", record.page)', 'put("widthPercent", record.widthPercent)', 'put("alignment", record.alignment)'):
            self.assertIn(x,self.s)
    def test_page_refresh_without_recreating_widgets(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('externalWidget.setPage(favorites.page(), favorites.pageCount())',a)
        for x in ('Policy.visible(record, page, pageCount)', 'wrappers[record.active]?.visibility', 'view.visibility = if (any)', 'page = nextPage; pageCount = nextCount', 'height = height, page = page'):
            self.assertIn(x,self.s)
        self.assertNotIn('render(force = true)',self.s.split('fun setPage(')[1].split('private fun applyPageVisibility')[0])
    def test_measured_width_and_explicit_save(self):
        for x in ('RESIZE_HORIZONTAL','provider.minResizeWidth','provider.maxResizeWidth','Policy.widthFor(available','params.width != pixels','widget.updateAppWidgetSize','state.place(id,','if (save(next))','setNegativeButton("Cancelar", null)'):
            self.assertIn(x,self.s)
