import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class Refactor557(unittest.TestCase):
    def test_dock_delegates_without_changing_gesture_gate(self):
        a=(L/'LauncherActivity.kt').read_text(); d=(L/'LauncherDockRenderer.kt').read_text()
        self.assertIn('LauncherDockRenderer.render(this, dockRow, dock.components()',a)
        self.assertIn('{ iconGesture.ownsStream }',a)
        self.assertEqual(d.count('if (!ownsStream())'),2)
        self.assertIn('LauncherDockLayout.slots(stored)',d)
        self.assertNotIn('getSharedPreferences',d)
    def test_compact_header(self):
        s=(L/'LauncherSettingsMenu.kt').read_text()
        for x in ('LauncherHeaderIcons.Kind.BACK','LauncherHeaderIcons.Kind.SEARCH','header.addView(searchToggle','header.addView(close','close.setOnClickListener { dialog.dismiss() }','searchRow.visibility = View.VISIBLE','searchRow.visibility = View.GONE','ui.dp(48)'):
            self.assertIn(x,s)
        self.assertNotIn('setNegativeButton("Fechar"',s)
    def test_icon_retry_is_bounded_and_bound_to_view(self):
        s=(L/'LauncherIcons.kt').read_text()
        for x in ('attempt >= 3','onDropped()','it.tag === token && it.isAttachedToWindow','bind(it, component, side, attempt + 1)','ticket == epoch.get() && !suspended && !destroyed','token.cancelled = true'):
            self.assertIn(x,s)
        self.assertNotIn('ic_module_placeholder); token.ready = true',s)
    def test_memory_cleanup_shared(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('trimLauncherCaches(level, LauncherMemoryPolicy.clearQueryCache(active, level))',s)
        self.assertIn('trimLauncherCaches(LauncherMemoryPolicy.RUNNING_CRITICAL, clearQuery = true)',s)
        self.assertEqual(s.count('externalWidget.trimPreviews(level)'),1)
