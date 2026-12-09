import unittest
from pathlib import Path
L=Path('tool/android/launcher_home')
class Margins482(unittest.TestCase):
    def test_preferences(self):
        a=(L/'LauncherAppearance.kt').read_text()
        for key in ('homeHorizontalMargin','homeVerticalMargin'):
            self.assertIn(f'val {key}: Int = LauncherLayoutPolicy.AUTO_MARGIN',a)
            self.assertIn(f'.putInt("{key}", {key})',a)
            self.assertIn(f'integer("{key}", LauncherLayoutPolicy.margins, LauncherLayoutPolicy.AUTO_MARGIN)',a)
            self.assertIn(f'{key} = defaults.{key}',(L/'LauncherAppearanceScope.kt').read_text())
            self.assertIn(f'"{key}"',(L/'LauncherBackupPolicy.kt').read_text())
    def test_insets_and_scope(self):
        a=(L/'LauncherActivity.kt').read_text()
        a += (L/'LauncherWindowLayout.kt').read_text()
        self.assertIn('horizontalMargin(appearance().desktop, drawer(), compact(), appearance().homeHorizontalMargin)',a)
        self.assertIn('verticalMargin(appearance().desktop, drawer(), compact(), appearance().homeVerticalMargin)',a)
        self.assertIn('view.setPadding(horizontal + bars.left, vertical + bars.top, horizontal + bars.right, vertical + maxOf(bars.bottom, keyboard.bottom))',a)
    def test_staged_edit(self):
        s=(L/'LauncherAppearanceDialog.kt').read_text()
        for key in ('horizontalMargin','verticalMargin'):
            self.assertIn(f'{key}.isEnabled = desktop.isChecked',s)
            self.assertIn(f'margins[{key}.selectedItemPosition]',s)
        self.assertIn('onSave(read())',s)
        self.assertNotIn('.save(',s)
