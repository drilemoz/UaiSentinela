"""Static contracts for internal widgets, not an Android instrumentation test."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
NATIVE = ROOT / 'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'

class Launcher415(unittest.TestCase):
    def test_private_staged_config(self):
        s = (NATIVE/'LauncherWidgetSettings.kt').read_text()
        for marker in ('"launcher_widgets"', 'Context.MODE_PRIVATE', 'LauncherWidgetPolicy.decode', 'LauncherWidgetPolicy.encode', 'setPositiveButton("Salvar", null)', 'setNeutralButton("Limpar", null)', 'setNegativeButton("Cancelar", null)', 'LauncherWidgetPolicy.canSave(selected)', 'onSave(LauncherWidgetConfig', 'dialog.dismiss()'):
            self.assertIn(marker, s)
        self.assertNotIn('.clear()', s)
        self.assertNotIn('launcher_home', s)

    def test_opt_in_and_bounds(self):
        s = (NATIVE/'LauncherWidgetPolicy.kt').read_text()
        for marker in ('MAX_SHORTCUTS = 4', 'HomeWidget.NONE', 'emptyList()', '.distinct().take(MAX_SHORTCUTS)', 'firstOrNull { it.id == widgetId }', 'widget != HomeWidget.NONE || shortcuts.isNotEmpty()'):
            self.assertIn(marker, s)

    def test_foreground_only(self):
        activity = (NATIVE/'LauncherActivity.kt').read_text()
        strip = (NATIVE/'LauncherWidgetStrip.kt').read_text()
        for marker in ('widgetConfig = LauncherWidgetSettings.read(this)', 'workspace.addView(widgetStrip.view', 'widgetStrip.render(widgetConfig, drawer)', 'widgetStrip.refresh()', 'handler.removeCallbacks(tick)', '8 -> LauncherWidgetSettings.show', 'LauncherWidgetSettings.save(this, next)'):
            self.assertIn(marker, activity)
        tick = activity.split('private val tick =')[1].split('override fun onCreate')[0]
        self.assertLess(tick.index('if (!active) return'), tick.index('refreshTelemetry()'))
        self.assertLess(tick.index('if (!active) return'), tick.index('widgetStrip.refresh()'))
        self.assertIn('handler.postDelayed(this, it)', tick)
        self.assertIn('if (drawer || !config.visible) View.GONE else View.VISIBLE', strip)
        self.assertIn('if (view.visibility != View.VISIBLE) return', strip)
        for forbidden in ('Handler(', 'postDelayed(', 'startService(', 'FlutterActivity', 'BatteryReader.snapshot', 'Executors.'):
            self.assertNotIn(forbidden, strip)

    def test_real_readings_and_actions(self):
        s = (NATIVE/'LauncherWidgetStrip.kt').read_text()
        for marker in ('SharedDeviceResources.snapshot(activity)', 'resources.availableMemory', 'resources.totalMemory', 'resources.availableStorage', 'SystemClock.elapsedRealtime()', 'HomeShortcut.ENERGY -> onEnergy()', 'HomeShortcut.UPDATES -> onUpdates()', 'Settings.Panel.ACTION_INTERNET_CONNECTIVITY', 'Settings.ACTION_BLUETOOTH_SETTINGS', 'Settings.ACTION_DISPLAY_SETTINGS', 'Settings.ACTION_SOUND_SETTINGS', 'Settings.ACTION_INTERNAL_STORAGE_SETTINGS'):
            self.assertIn(marker,s)
        self.assertIn('indisponível', (NATIVE/'LauncherResourceReading.kt').read_text())
        self.assertNotIn('setWifiEnabled',s)

    def test_mirror(self):
        for p in NATIVE.glob('*.kt'):
            self.assertEqual(p.read_bytes(), (ROOT/'tool/android/launcher_home'/p.name).read_bytes())
