import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]; L=R/'tool/android/launcher_home'
class Hit547(unittest.TestCase):
    def test_scroll_observer_is_not_replaced(self):
        a=(L/'LauncherActivity.kt').read_text(); w=(L/'LauncherExternalWidget.kt').read_text()
        self.assertEqual(a.count('grid.setOnScrollListener(')+a.count('setOnScrollListener(object : android.widget.AbsListView.OnScrollListener'),1)
        self.assertNotIn('grid.setOnScrollListener',w)
        self.assertIn('externalWidget.onGridScrolled()',a)
    def test_bound_identity_and_recycled_tile(self):
        a=(L/'LauncherActivity.kt').read_text(); h=(L/'LauncherGridHit.kt').read_text()
        self.assertIn('tile.boundComponent = app?.component',(L/'LauncherAppsAdapter.kt').read_text())
        self.assertIn('it.component == bound',h)
        self.assertIn('if (hit == null || hit.first.component != press.app.component)',a)
        self.assertIn('LauncherGridHit.resolvePress(grid, press.position, press.app.component',a)
        self.assertIn('press.copy(app = hit.first, tile = hit.second).takeIf(::validAppPress)',a)
        self.assertIn('grid.pointToPosition',h)
        self.assertIn('boundAppAt(grid, tile, position, appAt)',h)
        self.assertIn('boundTile.boundPosition != position',h)
    def test_swipe_on_home_icon_and_overlay_guard(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertNotIn('(drawer || fallbackPress == null)',a)
        self.assertIn('drawer || !workspaceOverlayAt(',a)
        self.assertIn('clearAppPress()', (L/'LauncherSwipeRouter.kt').read_text())
    def test_back_in_header(self):
        m=(L/'LauncherSettingsMenu.kt').read_text()
        self.assertIn('header.addView(back,',m); self.assertNotIn('root.addView(back,',m)
        self.assertIn('back.visibility = if (selected == null) View.GONE else View.VISIBLE',m)
    def test_mirror(self):
        for f in L.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/f.name).read_bytes())
