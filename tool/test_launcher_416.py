"""Static integration contracts; no Android or Flutter runtime execution."""
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[1]
NATIVE = ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela'
L = NATIVE/'launcher'

class Launcher416(unittest.TestCase):
    def test_same_allowlist(self):
        native = (L/'LauncherModuleRequest.kt').read_text().split('internal enum class ModuleGroup')[0]
        dart = (ROOT/'lib/app/launcher_module_routes.dart').read_text()
        self.assertEqual(set(re.findall(r'\("([a-z]+)",', native)), set(re.findall(r"'([a-z]+)' =>", dart)))
        self.assertIn('_ => null', dart)
        self.assertNotIn('startMonitorOnLoad', dart)
        self.assertNotIn('resumeMonitorOnLoad', dart)

    def test_bridge_and_mirror(self):
        native = (NATIVE/'MainActivity.kt').read_text()
        self.assertEqual(native, (ROOT/'tool/android/MainActivity.kt').read_text())
        self.assertIn('LauncherModuleRequest.peek(SystemClock.elapsedRealtime())', native)
        self.assertIn('"acknowledge" ->', native)
        self.assertEqual(native.count('launcherModulesChannel?.invokeMethod("available", null)'), 2)
        self.assertIn('launcherModulesChannel?.setMethodCallHandler(null)', native)
        self.assertNotIn('getStringExtra("launcher_module', native)
        self.assertIn('pending = null', (L/'LauncherModuleRequest.kt').read_text())

    def test_native_user_action(self):
        activity = (L/'LauncherActivity.kt').read_text()
        for marker in ('9 -> showModules()', 'NativeModule.ENERGY -> showEnergy()', '6 -> openModule(LauncherModule.UPDATES)', '::openModule', 'LauncherModuleRequest.offer(module, SystemClock.elapsedRealtime(), origin)', 'LauncherModuleRequest.clear()', 'MainActivity::class.java'):
            self.assertIn(marker, activity)
        self.assertNotIn('putExtra("launcher_module', activity)
        self.assertIn('else -> shortcut.module?.let(onModule)', (L/'LauncherWidgetStrip.kt').read_text())

    def test_gate_and_lifecycle(self):
        app = (ROOT/'lib/app/app.dart').read_text()
        self.assertIn('DiagnosticRecoveryHost(child: _StartupGate(onReady: _enableModuleRequests))', app)
        self.assertIn('if (mounted) widget.onReady()', app)
        self.assertIn('_moduleChannel.setMethodCallHandler(null)', app)
        drain = app.split('Future<void> _checkModuleRequest() async {',1)[1].split('@override',1)[0]
        for marker in ('!_moduleReady', 'AppLifecycleState.resumed', '_checkingModule', "invokeMapMethod<String, String>('peek')", 'onboardingCompleted()', 'AppLaunchMode.normal', 'TransmitterExclusivePolicy.enabled', 'navigator.push<void>(route)', '_moduleNavigation.presence(name)', 'ModuleRoutePresence.absent'):
            self.assertIn(marker, drain)
        self.assertLess(drain.index('onboardingCompleted()'), drain.index('navigator.push<void>'))
        self.assertLess(drain.index('TransmitterExclusivePolicy.enabled'), drain.index('navigator.push<void>'))
        self.assertNotIn('pushAndRemoveUntil', drain)

    def test_shortcut_compatibility(self):
        policy = (L/'LauncherWidgetPolicy.kt').read_text()
        for id in ('internet','bluetooth','display','sound','storage'):
            self.assertIn(f'"{id}"', policy)
        self.assertIn('NativeModule.ENERGY.id', policy)
        self.assertIn('LauncherModule.UPDATES.id', policy)
        self.assertIn('MAX_SHORTCUTS = 4', policy)
        self.assertEqual(policy.count('"module_'), 10)
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(), (ROOT/'tool/android/launcher_home'/p.name).read_bytes())
