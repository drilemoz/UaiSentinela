import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
HOME = ROOT / 'tool/android/launcher_home'
MIRROR = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'

class HomeModule577(unittest.TestCase):
    def test_mirrors(self):
        for path in HOME.glob('*.kt'):
            self.assertEqual(path.read_bytes(), (MIRROR / path.name).read_bytes(), path.name)

    def test_atomic_migration(self):
        src = (HOME / 'LauncherFavorites.kt').read_text()
        block = src.split('fun installSentinelaFolder', 1)[1].split('fun placeAt', 1)[0]
        self.assertIn('if (sentinelaMigrationDone()) return false', block)
        self.assertIn('if (!readable) return false', block)
        self.assertIn('if (pages.any { marker in it })', block)
        self.assertIn('writeSlots(edit, target.page, next)', block)
        self.assertIn('return edit.commit()', block)
        self.assertNotIn('selectPage(', block)
        self.assertNotIn('remove(', block)

    def test_shared_folder(self):
        helper = (HOME / 'LauncherSentinelaHome.kt').read_text()
        self.assertIn('LauncherDrawerFolders.project', helper)
        self.assertIn('LauncherDrawerFolderPolicy.SENTINELA_ID', helper)
        self.assertIn('migrationReservedSlots', helper)
        self.assertIn('LauncherClockPlacement.available', helper)
        self.assertIn('filterNot', helper)

    def test_route_receipt(self):
        dart = (ROOT / 'lib/app/app.dart').read_text()
        native = (ROOT / 'tool/android/MainActivity.kt').read_text()
        self.assertIn("'isCurrent'", dart)
        self.assertIn('"isCurrent"', native)
        self.assertIn("await _acknowledgeModule(token, 'pushed')", dart)
        self.assertIn('_moduleNavigation.presence(name) != ModuleRoutePresence.absent', dart)
        self.assertIn('LauncherModuleRequest.validOutcome(outcome)', native)
        self.assertIn('mainNewIntent id=', native)

if __name__ == '__main__':
    unittest.main()
