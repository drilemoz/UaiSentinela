import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]; L=R/'tool/android/launcher_home'
class Refactor544(unittest.TestCase):
    def test_folder_members_are_revalidated(self):
        s=(L/'LauncherFolderDialogs.kt').read_text()
        self.assertIn('it.id == id && row.key in it.members',s)
        self.assertEqual(s.count('currentMember(id, row)'),2)
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('showAppActions(app, folderId = id)',a)
        self.assertIn('folders.remove(folderId, app.component.flattenToString())',a)
        self.assertNotIn('private fun reorderFolder(',a)
    def test_memory_bound(self):
        a=(L/'LauncherActivity.kt').read_text()
        self.assertIn('drawerController.clearCache()',a.split('override fun onStop()')[1].split('override fun onActivityResult')[0])
        self.assertIn('trimLauncherCaches(LauncherMemoryPolicy.RUNNING_CRITICAL, clearQuery = true)',a.split('override fun onLowMemory()')[1].split('\n    }')[0])
        self.assertIn('if (clearQuery) drawerController.clearCache()',a.split('private fun trimLauncherCaches')[1].split('\n    }')[0])
        self.assertIn('budgetLimit = LauncherMemoryPolicy.PICKER_BUDGET',(L/'LauncherAppNamesDialog.kt').read_text())
        self.assertIn('coerceAtMost(budgetLimit.coerceAtLeast(1))',(L/'LauncherIcons.kt').read_text())
    def test_gesture_diagnostics(self):
        a=(L/'LauncherActivity.kt').read_text()
        for t in ('TAP_REJECTED_TARGET','TAP_REJECTED_INTERRUPTED','TAP_REJECTED_MOVEMENT','TAP_REJECTED_OTHER'):
            self.assertIn('TraceEvent.'+t,a+(L/'LauncherPhysicalPressRouter.kt').read_text())
        self.assertIn('LauncherGesturePolicy.iconSlop(ViewConfiguration.get(context).scaledTouchSlop.toFloat(), stationary)',(L/'LauncherPhysicalPressRouter.kt').read_text())
    def test_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
