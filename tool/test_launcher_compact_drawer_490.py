import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class CompactDrawer490(unittest.TestCase):
    def test_collapsed_and_restored(self):
        a=((L/'LauncherActivity.kt').read_text() + (L/'LauncherHomePages.kt').read_text())
        for token in ('private var searchExpanded = false','outState.putBoolean("searchExpanded", searchExpanded)','searchRow.visibility = if (drawer && searchExpanded) View.VISIBLE else View.GONE','setOnClickListener { setDrawerSearch(!searchExpanded) }','drawer && searchExpanded -> setDrawerSearch(false)','if (!open) setDrawerSearch(false)','if (search.text.isNotEmpty()) search.text.clear()','if (drawer && searchExpanded && search.hasFocus() && search.isShown)'):
            self.assertIn(token,a)
        self.assertLess(a.index('add(sectionRow, 2)'),a.index('add(searchRow)'))
    def test_pagination_and_space(self):
        a=((L/'LauncherActivity.kt').read_text() + (L/'LauncherHomePages.kt').read_text())
        p=(L/'LauncherPageIndicatorPolicy.kt').read_text()
        self.assertIn('= drawer || position == "top"',p)
        self.assertIn('gestureHandle.visibility = if (!drawer && !appearance.showDock) View.VISIBLE else View.GONE',a)
        self.assertIn('(gestureHandle.parent as View).visibility = gestureHandle.visibility',a)
        self.assertIn('drawerBack = LauncherHeaderIcons.button(this, design, LauncherHeaderIcons.Kind.BACK, "Voltar à tela inicial") { showDrawer(false) }',a)
        self.assertIn('if (drawer) {\n            pageBar.visibility = View.GONE',a)
    def test_widget_edit_transaction(self):
        w=(L/'LauncherExternalWidget.kt').read_text(); e=(L/'LauncherWidgetGridEditor.kt').read_text()
        for token in ('Editar diretamente na HOME','initial !in candidates','cell !in availableCells(id,cell.wide,cell.tall)','state.record(id)?.cell != initial','save(state.placeCell(id,sourcePage,cell))','fun cancelGridEdit(): Boolean','cancelGridEdit()\n        page = nextPage'):
            self.assertIn(token,w)
        for token in ('Policy.snap(anchor, origin, candidates','MotionEvent.ACTION_POINTER_DOWN -> tracking = false','onSave(selected)','onCancel()'):
            self.assertIn(token,e)
        self.assertNotIn('save(',e)
