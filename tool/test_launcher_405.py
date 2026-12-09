"""Contratos estáticos da primeira etapa HOME. Não substituem compilação Android."""
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
A = '{http://schemas.android.com/apk/res/android}'
NATIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela'

class Launcher405(unittest.TestCase):
    def test_home_optional_and_original_entry(self):
        manifest = ET.parse(ROOT / 'android/app/src/main/AndroidManifest.xml').getroot()
        activities = {a.get(A+'name'): a for a in manifest.findall('application/activity')}
        home = activities['.launcher.LauncherActivity']
        self.assertEqual(home.get(A+'exported'), 'true')
        self.assertNotEqual(home.get(A+'taskAffinity'), activities['.MainActivity'].get(A+'taskAffinity'))
        self.assertEqual({c.get(A+'name') for c in home.findall('intent-filter/category')}, {'android.intent.category.HOME', 'android.intent.category.DEFAULT', 'android.intent.category.LAUNCHER'})
        self.assertNotIn('android.intent.category.LAUNCHER', {c.get(A+'name') for c in activities['.MainActivity'].findall('intent-filter/category')})

    def test_scoped_visibility(self):
        manifest = ET.parse(ROOT / 'android/app/src/main/AndroidManifest.xml').getroot()
        self.assertNotIn('android.permission.QUERY_ALL_PACKAGES', {p.get(A+'name') for p in manifest.findall('uses-permission')})
        self.assertTrue(any(i.find('action').get(A+'name') == 'android.intent.action.MAIN' and any(c.get(A+'name') == 'android.intent.category.LAUNCHER' for c in i.findall('category')) for i in manifest.findall('queries/intent')))

    def test_bootstrap_sync(self):
        self.assertEqual((ROOT/'tool/AndroidManifest.xml').read_bytes(), (ROOT/'android/app/src/main/AndroidManifest.xml').read_bytes())
        for source in (ROOT/'tool/android/launcher_home').glob('*.kt'):
            self.assertEqual(source.read_bytes(), (NATIVE/'launcher'/source.name).read_bytes())
        self.assertEqual((ROOT/'tool/android/MainActivity.kt').read_bytes(), (NATIVE/'MainActivity.kt').read_bytes())
        self.assertIn('tool/android/launcher_home/', (ROOT/'tool/bootstrap_android.sh').read_text())

    def test_design_tokens_and_preference(self):
        dart = (ROOT/'lib/core/uaisentinela_design.dart').read_text()
        kotlin = (NATIVE/'launcher/LauncherDesign.kt').read_text() + (NATIVE/'launcher/SharedAppearancePolicy.kt').read_text()
        for token in ['0xFF06111E', '0xFF0C1A29', '0xFF102338', '0xFF16B8FF', '0xFFF3F7FB', '0xFF006FA8']:
            self.assertIn(token, dart)
            self.assertIn(token, kotlin)
        self.assertIn('appearance_settings.json', kotlin)

    def test_native_flow_and_lifecycle(self):
        activity = (NATIVE/'launcher/LauncherActivity.kt').read_text()
        self.assertIn('startActivityForResult(manager.createRequestRoleIntent(RoleManager.ROLE_HOME)', activity)
        self.assertIn('Settings.ACTION_HOME_SETTINGS', activity)
        self.assertIn('MainActivity::class.java', activity)
        self.assertIn('BatteryReader.snapshot(this)', activity)
        self.assertIn('BatteryTimeEstimate.Estimate', (NATIVE/'launcher/LauncherEnergyReading.kt').read_text())
        self.assertIn('handler.removeCallbacks(tick)', activity)
        self.assertIn('worker.shutdownNow()', activity)
        self.assertIn('ticket != generation', activity)
        self.assertIn('WindowInsetsCompat.Type.ime()', (NATIVE/'launcher/LauncherWindowLayout.kt').read_text())

    def test_preview_bridge(self):
        for path in [NATIVE/'MainActivity.kt', ROOT/'lib/screens/settings_screen.dart']:
            self.assertIn('uaisentinela/launcher', path.read_text())
            self.assertIn('openPreview', path.read_text())
