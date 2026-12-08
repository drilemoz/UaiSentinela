"""Static contracts, not Android UI tests."""
import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class Gesture475(unittest.TestCase):
    def test_staged_edits(self):
        s=(L/'LauncherGestureSettings.kt').read_text()
        self.assertIn('draft.putAll(LauncherGesturePolicy.defaults())',s)
        self.assertIn('draft[direction] = it',s)
        self.assertNotIn('.clear()',s)
        self.assertEqual(s.count('edit.apply()'),1)
        self.assertIn('setPositiveButton("Salvar")',s)
        self.assertIn('setNegativeButton("Cancelar", null)',s)
    def test_choices(self):
        s=(L/'LauncherGestureSettings.kt').read_text()
        for token in ['HomeDirection.values()', 'HomeAction.values()', 'group.check(', 'group.checkedRadioButtonId', 'direction.symbol', 'draft.getValue(direction).label', 'ui.style(picker)', 'ui.style(dialog)']:
            self.assertIn(token,s)
    def test_context(self):
        s=(L/'LauncherGestureSettings.kt').read_text()
        for token in ['if (desktop)', 'área de trabalho limpa', 'rolagem vertical tem prioridade', 'exploração por toque', 'gaveta horizontal']:
            self.assertIn(token,s)
    def test_fallback(self):
        s=(L/'LauncherActivity.kt').read_text().split('private fun showAppActions(')[1].split('private fun showDrawerSettings')[0]
        for token in ['android.widget.PopupWindow', 'buildPanel { dialog.dismiss() }', 'close(); action(); filterApps()', 'ui.style(dialog)']:
            self.assertIn(token,s)
        self.assertNotIn('.setItems(',s)
