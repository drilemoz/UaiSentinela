"""Static source contracts; Android touch and layout still require device testing."""
import unittest
from pathlib import Path
L = Path('tool/android/launcher_home')
class Clock481(unittest.TestCase):
    def test_margins_home_only(self):
        self.assertIn('if (desktop && !drawer) 4 else if (compact) 12 else 16', (L/'LauncherLayoutPolicy.kt').read_text())
        a=(L/'LauncherActivity.kt').read_text()
        a += (L/'LauncherWindowLayout.kt').read_text()
        self.assertIn('horizontal + bars.left',a)
        self.assertIn('horizontal + bars.right',a)
        self.assertIn('private fun renderMode() {\n        renderWallpaper()\n        ViewCompat.requestApplyInsets(root)',a)
    def test_draft_and_save(self):
        a=(L/'LauncherClockEditors.kt').read_text().split('fun showClockEditor()')[1]
        self.assertEqual(a.count('saveClockPlacement('),1)
        self.assertIn('saveClockPlacement(LauncherClockPolicy.normalize(draft.x, draft.y, draft.size))',a)
        self.assertIn('preview.configure(draft)',a)
        self.assertIn('onPreviewChanged(next)',a)
        self.assertIn('setNegativeButton("Cancelar", null)',a)
    def test_preview_gestures_and_geometry(self):
        p=(L/'LauncherClockPreview.kt').read_text()
        for token in ('ACTION_POINTER_DOWN','ACTION_POINTER_UP','ACTION_CANCEL','LauncherClockPolicy.move','LauncherClockPolicy.scaledSize','LauncherClockPolicy.layout','requestDisallowInterceptTouchEvent(false)'):
            self.assertIn(token,p)
        self.assertNotIn('SharedPreferences',p)
        for filename in ('LauncherClockPreview.kt','LauncherClockSurface.kt'):
            for token in ('LauncherClockPolicy.requestedWidthDp','LauncherClockPolicy.requestedHeightDp'):
                self.assertIn(token,(L/filename).read_text())
    def test_size_and_backup(self):
        self.assertIn('MAX_SIZE = 112',(L/'LauncherClockPolicy.kt').read_text())
        self.assertIn('LauncherClockPolicy.MIN_SIZE..LauncherClockPolicy.MAX_SIZE',(L/'LauncherBackupPolicy.kt').read_text())
