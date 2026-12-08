import unittest
from pathlib import Path
L=Path('tool/android/launcher_home')
class DirectClock483(unittest.TestCase):
    def test_edit_entry_and_commit(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('Editar diretamente na HOME',a)
        s=a.split('private fun beginClockEdit()')[1].split('private fun beginClockDrag()')[0]
        self.assertIn('clockEdit = next',s)
        self.assertEqual(s.count('names.setClockConfig('),1)
        self.assertIn('if (save) names.setClockConfig(',s)
        self.assertIn('finishClockEdit(false)',s)
        self.assertIn('showClockEditor(); return',s)
    def test_lifecycle(self):
        a=(L/'LauncherActivity.kt').read_text()
        for func in ('onPause()', 'onDestroy()', 'returnToWorkspace()', 'selectPage(index: Int)', 'setOrganizing(enabled: Boolean)'):
            self.assertIn('finishClockEdit(false)',a.split('fun '+func)[1].split('\n    }')[0])
        self.assertIn('clockEdit != null -> finishClockEdit(false)',a)
        self.assertIn('if (open) { finishClockEdit(false); cancelClockDrag() }',a)
    def test_gesture_isolated(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('val config = clockEdit ?: names.clockConfig()',a)
        self.assertIn('clockEditTouch = clockSurface.getGlobalVisibleRect',a)
        self.assertIn('ancestor.setMotionEventSplittingEnabled(false)',a)
        self.assertIn('view.setMotionEventSplittingEnabled(split)',a)
        s=(L/'LauncherClockSurface.kt').read_text()
        for token in ('onInterceptTouchEvent','ACTION_POINTER_DOWN','ACTION_POINTER_UP','event.actionIndex','ACTION_CANCEL','g.move(', 'g.resize(', 'editBar?.measure','bar.layout(', 'IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS'):
            self.assertIn(token,s)
        self.assertNotIn('SharedPreferences',s)
