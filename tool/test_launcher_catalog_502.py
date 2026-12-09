"""Catalog, bridge and stable shortcut contracts (static)."""
import re
import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
L = ROOT / 'tool/android/launcher_home'
A = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'

class Catalog502(unittest.TestCase):
    def test_catalog_has_distinct_typed_destinations(self):
        text = (L/'LauncherModuleRequest.kt').read_text()
        flutter = text.split('internal enum class ModuleGroup')[0]
        native = text.split('internal enum class NativeModule')[1].split('internal sealed class')[0]
        ids = re.findall(r'\("([a-z_]+)",', flutter)
        native_ids = re.findall(r'\("([a-z_]+)",', native)
        self.assertEqual(set(ids), {'maps','trips','cameras','history','device','settings','health','appearance','backup','diagnostics','updates','monitor','clock','gallery','statistics'})
        self.assertEqual(native_ids, ['energy','al_systems'])
        self.assertEqual(len(set(ids + native_ids)), 17)
        self.assertIn('fun offer(module: LauncherModule', text)
        self.assertIn('LauncherModule.values().map { ModuleEntry.Flutter(it) }', text)
        self.assertIn('NativeModule.values().map { ModuleEntry.Native(it) }', text)
    def test_menu_dispatch_and_existing_monitor_screen(self):
        activity = (L/'LauncherActivity.kt').read_text()
        self.assertIn('LauncherModuleCatalog.inGroup(group)', activity)
        self.assertIn('entry.symbol, entry.label, entry.description', activity)
        self.assertIn('is ModuleEntry.Flutter -> openModule(entry.module, origin)', activity)
        self.assertIn('NativeModule.ENERGY -> showEnergy()', activity)
        self.assertIn('NativeModule.AL_SYSTEMS -> syncCenter.show()', activity)
        routes = (ROOT/'lib/app/launcher_module_routes.dart').read_text()
        self.assertIn("'monitor' => const MonitorConnectScreen()", routes)
        self.assertNotIn("'energy' =>", routes)
        self.assertNotIn("'al_systems' =>", routes)
    def test_bootstrap_mirrors(self):
        for name in ('LauncherActivity.kt','LauncherModuleRequest.kt','LauncherWidgetPolicy.kt'):
            self.assertEqual((A/name).read_bytes(), (L/name).read_bytes())
