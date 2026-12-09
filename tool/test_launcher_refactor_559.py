"""Static integration contracts for extracted page, shortcut and grid motion UI."""
import unittest
from pathlib import Path
L = Path(__file__).resolve().parent / 'android/launcher_home'

class Refactor559(unittest.TestCase):
    def test_page_dialogs_use_live_state_and_keep_guards(self):
        a = (L/'LauncherActivity.kt').read_text()
        p = (L/'LauncherPageDialogs.kt').read_text()
        self.assertIn('LauncherPageDialogs(this, favorites, { design }, { appsByComponent }', a)
        self.assertIn('{ localDrag != null || clockDrag != null }, { drawer }, ::showDrawer', a)
        self.assertIn('if (dragging() || activity.isDestroyed) return', p)
        self.assertIn('if (dragging() || drawer()) return', p)
        self.assertIn('index > 0 && favorites.isPageEmpty(index)', p)
        self.assertIn('favorites.transfer(app.component, pages[which], move)', p)
        self.assertNotIn('private fun managePage(index:', a)
        self.assertNotIn('private fun changePageOrder(', a)

    def test_shortcut_editor_rechecks_availability_and_preserves_save(self):
        a = (L/'LauncherActivity.kt').read_text()
        e = (L/'LauncherShortcutEditor.kt').read_text()
        self.assertEqual(e.count('if (!available(app.component)) return'), 2)
        self.assertIn('saveName(app.component, value)', e)
        self.assertIn('if (available(app.component)) { organization[index].second(); filterApps() }', e)
        self.assertIn('{ component, value -> names.set(component, value); refreshAppNames(); filterApps() }', a)
        self.assertNotIn('getSharedPreferences', e)

    def test_motion_only_applies_view_operations(self):
        a = (L/'LauncherActivity.kt').read_text()
        m = (L/'LauncherGridMotion.kt').read_text()
        for token in ('grid.animate().cancel()', 'grid.alpha = 1f', 'grid.translationY = 0f', 'grid.translationX = 0f', 'grid.scaleX = 1f', 'grid.scaleY = 1f', 'translationY(0f)', 'translationX(0f)'):
            self.assertIn(token, m)
        for token in ('postDelayed', 'withEndAction', 'setSelection', 'getSharedPreferences'):
            self.assertNotIn(token, m)
        for token in ('LauncherGridMotion.reset(grid)', 'LauncherGridMotion.drawer(grid, plan.alpha', 'LauncherGridMotion.page(grid, plan.alpha'):
            self.assertIn(token, a)
