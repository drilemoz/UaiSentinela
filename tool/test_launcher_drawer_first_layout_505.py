import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ACTIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherActivity.kt'
MIRROR = ROOT / 'tool/android/launcher_home/LauncherActivity.kt'

class DrawerFirstLayout505(unittest.TestCase):
    def setUp(self):
        self.source = ACTIVE.read_text()

    def test_drawer_rebind_before_first_frame(self):
        block = self.source.split('private val drawerGeometryPreDraw =', 1)[1].split('private var drawerPageSize', 1)[0]
        for token in ('grid.width <= 0', 'grid.height <= 0', 'drawerGeometryDirty = false', 'updateGridColumns(refresh = false)', 'filterDrawer()', 'grid.invalidateViews()', 'grid.requestLayout()', 'false // Do not display'):
            self.assertIn(token, block)
        self.assertLess(block.index('updateGridColumns'), block.index('filterDrawer()'))
        self.assertLess(block.index('filterDrawer()'), block.index('grid.invalidateViews()'))

    def test_resize_and_mode_changes(self):
        self.assertIn('resetDrawerMotion()\n        if (drawer) drawerGeometryDirty = true', self.source)
        self.assertIn('if (drawer) {\n            drawerGeometryDirty = true\n            drawerRestorePending = !searchExpanded', self.source)
        self.assertIn('bottom - top != oldBottom - oldTop', self.source)
        self.assertIn('grid.viewTreeObserver.addOnPreDrawListener(drawerGeometryPreDraw)', self.source)
        self.assertIn('grid.viewTreeObserver.removeOnPreDrawListener(drawerGeometryPreDraw)', self.source)

    def test_filter_only_when_search_open(self):
        self.assertIn('val query = if (searchExpanded) search.text.toString().trim() else ""', self.source)

    def test_mirror(self):
        self.assertEqual(ACTIVE.read_bytes(), MIRROR.read_bytes())
