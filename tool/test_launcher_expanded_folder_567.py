import unittest
from pathlib import Path
L = Path(__file__).resolve().parent/'android/launcher_home'
class ExpandedFolder567(unittest.TestCase):
    def test_shared_folder_presentation(self):
        drawer=(L/'LauncherDrawerFolders.kt').read_text()
        home=(L/'LauncherFolderDialogs.kt').read_text()
        self.assertIn('expandedFolder = !preferences.popup(folder.id)', drawer)
        self.assertIn('showItems(activity, design,',drawer)
        self.assertIn('showItems(activity, design,',home)
        self.assertNotIn('design.copy(dark = false)',drawer + home)
        self.assertIn('expandedFolder = !preferences.popup(id)',home)
    def test_window_header_and_scrolling(self):
        e=(L/'LauncherExpandedFolder.kt').read_text(); p=(L/'LauncherAppNamesDialog.kt').read_text()
        for token in ('ColorDrawable(design.surface)','setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)','Fechar pasta','ui.dp(48)','SOFT_INPUT_ADJUST_RESIZE','setCancelable(true)'):
            self.assertIn(token,e)
        for token in ('LinearLayout.LayoutParams(-1, 0, 1f)','if (folderSurface && folderGrid) 64 else 40','expandedFolder: Boolean = false','dialog.dismiss(); action()','root.animate().cancel(); loader.destroy()'):
            self.assertIn(token,p)
    def test_clock_draft_delegation(self):
        a=(L/'LauncherActivity.kt').read_text(); e=(L/'LauncherClockEditors.kt').read_text()
        self.assertIn('::saveClockPlacement, ::renderDesktopClock',a)
        self.assertIn('private fun showClockEditor() = clockEditors().showClockEditor()',a)
        self.assertIn('if (!saveClockPlacement(LauncherClockPolicy.normalize(draft.x, draft.y, draft.size)))',e)
        self.assertIn('onPlacementSaved()',e)
    def test_catalog_worker_keeps_publication_guard(self):
        a=(L/'LauncherActivity.kt').read_text(); q=(L/'LauncherAppCatalogLoader.kt').read_text()
        self.assertIn('LauncherAppCatalogLoader.query(applicationContext, seedDock)',a)
        self.assertIn('ticket != generation',a)
        self.assertIn('if (seedDock) LauncherApps.defaultDock(context, catalog)',q)
        self.assertNotIn('android.app.Activity',q)
