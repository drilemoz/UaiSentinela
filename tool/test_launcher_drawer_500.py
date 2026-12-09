import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class Drawer500(unittest.TestCase):
    def test_search_is_scrollable(self):
        a=((L/'LauncherActivity.kt').read_text() + (L/'LauncherHomePages.kt').read_text())
        for marker in ('drawer && !searchExpanded && appearance.drawerMode == "horizontal"', 'if (searchExpanded) LauncherGridPolicy.searchRows(', 'grid.isFastScrollEnabled = !horizontalDrawer()', 'grid.isVerticalScrollBarEnabled = !horizontalDrawer()'):
            self.assertIn(marker,a)
        self.assertIn('if (drawer) {\n            pageBar.visibility = View.GONE\n            return',a)
    def test_bounded_prewarm(self):
        s=(L/'LauncherIcons.kt').read_text()
        for marker in ('fun prewarm(', 'warmGeneration', 'executor.queue.isNotEmpty()', 'cache.size().toLong() + bitmap.allocationByteCount <= cache.maxSize()', 'view.setImageResource(R.drawable.ic_module_placeholder)', 'old.ready', 'ticket != epoch.get()'):
            self.assertIn(marker,s)
        self.assertIn('icons.prewarm(apps.map { it.component })',(L/'LauncherActivity.kt').read_text())
    def test_stable_cell_geometry(self):
        s=(L/'LauncherGridPolicy.kt').read_text()
        self.assertIn('fun searchRows(icon: Int, lineHeight: Int, padding: Int, minTouch: Int)',s)
        self.assertIn('return DrawerRows(1, h, i, 2, pad)',s)
