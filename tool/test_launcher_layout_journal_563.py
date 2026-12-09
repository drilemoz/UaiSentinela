from pathlib import Path
import unittest
L = Path(__file__).resolve().parent / 'android/launcher_home'
class LayoutJournal563(unittest.TestCase):
    def test_window_delegation_and_dynamic_insets(self):
        a=(L/'LauncherActivity.kt').read_text(); w=(L/'LauncherWindowLayout.kt').read_text()
        self.assertIn('LauncherWindowLayout.build(this, { design }, { appearance }, { drawer }, { compact }, ::handleDirectDrop)',a)
        self.assertNotIn('WindowCompat.setDecorFitsSystemWindows',a)
        self.assertIn('WindowCompat.setDecorFitsSystemWindows(activity.window, false)',w)
        self.assertIn('LauncherLayoutPolicy.controlLimit(size, compact())',w)
        self.assertIn('appearance().homeVerticalMargin',w)
        self.assertIn('return Views(root, controls, landscape)',w)
    def test_search_keeps_callbacks_in_activity(self):
        a=(L/'LauncherActivity.kt').read_text(); w=(L/'LauncherHomeSearchBar.kt').read_text()
        self.assertIn('LauncherHomeSearchBar.build(this, design, wallpaperVisible,',a)
        self.assertIn('homeRecentSearch = true\n                showDrawer(true); setDrawerSearch(true)',a)
        self.assertIn('onSearch()',w); self.assertIn('onStore()',w)
        self.assertNotIn('showDrawer(',w)
    def test_journal_keeps_atomic_write_and_fail_closed(self):
        j=(L/'LauncherExternalWidgetJournal.kt').read_text(); h=(L/'LauncherExternalWidget.kt').read_text()
        for marker in ('launcher-external-widget-v1.json','journal.startWrite()', 'journal.finishWrite(stream)', 'journal.failWrite(stream)', 'require(journalReadable && next.valid())', 'Policy.migrate(decode(json))', 'put("schema", 4)', 'journalReadable = false'):
            self.assertIn(marker,j)
        self.assertIn('if (!widgetJournal.save(next)) return false\n        state = next',h)
        self.assertIn('if (journalReadable) owned()?.let',h)
        self.assertNotIn('host.deleteAppWidgetId',j)
        self.assertNotIn('AtomicFile(',h)
