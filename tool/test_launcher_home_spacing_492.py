import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
L = ROOT / 'tool/android/launcher_home'

class HomeSpacing492(unittest.TestCase):
    def test_persistence_and_migration(self):
        model = (L / 'LauncherAppearance.kt').read_text()
        backup = (L / 'LauncherBackupPolicy.kt').read_text()
        restore = (L / 'LauncherAppearanceScope.kt').read_text()
        for key in ['homeHorizontalGap', 'homeVerticalGap', 'homeDistribution']:
            self.assertIn(f'"{key}"', model)
            self.assertIn(f'"{key}"', backup)
            self.assertIn(f'{key} = defaults.{key}', restore)
        self.assertIn('migrateHomeGap(legacyGap)', model)
        self.assertIn('homeGaps, migratedGap', model)

    def test_independent_grid_and_position_picker(self):
        activity = (L / 'LauncherActivity.kt').read_text()
        self.assertIn('if (drawer) LauncherGridPolicy.spacing(appearance.drawerGap, 4)', activity)
        self.assertIn('if (vertical) appearance.homeVerticalGap else appearance.homeHorizontalGap', activity)
        self.assertIn('LauncherGridPolicy.homeSpacing(appearance.homeHorizontalGap, 4)', activity)
        self.assertIn('LauncherGridPolicy.homeRowHeight(appearance.homeDistribution', activity)
        self.assertIn('LauncherFavorites.MAX_FAVORITES, count, compactMinimum, minHeight', activity)
        self.assertIn('selectGridStart()', activity)

    def test_staged_settings(self):
        dialog = (L / 'LauncherAppearanceDialog.kt').read_text()
        for marker in ['Espaçamento horizontal', 'Espaçamento vertical', 'Distribuição das linhas', 'Ajustar à altura', 'distribution.isEnabled = desktop.isChecked', 'homeRows.isEnabled = !desktop.isChecked || distribution.selectedItemPosition != 1', 'homeDistribution = distributions[distribution.selectedItemPosition]']:
            self.assertIn(marker, dialog)
        self.assertIn('onSave(read())', dialog)

if __name__ == '__main__':
    unittest.main()
