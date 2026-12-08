import unittest
from pathlib import Path
L=Path(__file__).resolve().parents[1]/'tool/android/launcher_home'
class Indicator485(unittest.TestCase):
    def test_drawer_independent(self):
        s=(L/'LauncherActivity.kt').read_text().split('private fun renderPages()')[1].split('private fun selectPage(')[0]
        for marker in ('policy.aboveGrid(appearance.pageIndicatorPosition, drawer)', 'if (drawer) 14f', 'if (horizontalDrawer())', 'pageIndicator.text = "${drawerPage + 1}/$pages"','policy.visible(appearance.pageIndicatorVisibility, appearance.desktop, count, organizing)', 'policy.text(appearance.pageIndicatorStyle, appearance.desktop, current, count)'):
            self.assertIn(marker,s)
        self.assertNotIn('favorites.selectPage(',s)
    def test_persistence_and_scope(self):
        keys=('pageIndicatorStyle','pageIndicatorSize','pageIndicatorPosition','pageIndicatorAlignment','pageIndicatorVisibility')
        for f in ('LauncherAppearance.kt','LauncherAppearanceScope.kt','LauncherBackupPolicy.kt','LauncherAppearanceDialog.kt'):
            s=(L/f).read_text()
            for key in keys: self.assertIn(key,s)
        s=(L/'LauncherAppearanceScope.kt').read_text().split('Scope.DRAWER ->')[1]
        for key in keys: self.assertNotIn(key,s)
    def test_staged_preview_and_position(self):
        s=(L/'LauncherAppearanceDialog.kt').read_text()
        for marker in ('val indicatorForm = ui.column().apply { visibility = View.GONE }','fun previewIndicator()', 'pagePreview.textSize', 'pagePreview.gravity', 'it.onItemSelectedListener = previewListener','setPositiveButton("Salvar") { _, _ -> onSave(read()) }'):
            self.assertIn(marker,s)
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('parent.addView(pageBar, destination, params)',a)
        self.assertIn('barIndex < gridIndex',a)
        self.assertIn('12 -> managePages()',a)
