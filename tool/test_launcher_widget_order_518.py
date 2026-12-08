from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class WidgetOrder518(unittest.TestCase):
    def test_draft_order(self):
        s=(L/'LauncherWidgetSettings.kt').read_text()
        for marker in ('LauncherWidgetPolicy.shortcutGroups()', 'LauncherWidgetPolicy.moveShortcut(order, shortcut, -1)', 'LauncherWidgetPolicy.moveShortcut(order, shortcut, 1)', 'LauncherWidgetPolicy.selectedOrder(order, selected)', 'order = emptyList()', 'onSave(LauncherWidgetConfig(choices[widget.selectedItemPosition], savedOrder))'):
            self.assertIn(marker,s)
        self.assertEqual(s.count('onSave(LauncherWidgetConfig'),1)
    def test_order_consumed(self):
        self.assertIn('config.shortcuts.forEach', (L/'LauncherWidgetStrip.kt').read_text())
        self.assertIn('MAX_SHORTCUTS = 4', (L/'LauncherWidgetPolicy.kt').read_text())
    def test_mirrors(self):
        for n in ('LauncherWidgetSettings.kt','LauncherWidgetPolicy.kt'):
            self.assertEqual((L/n).read_bytes(),(A/n).read_bytes())
