import unittest
from pathlib import Path
from tool.check_startup_news_420 import validate

ROOT = Path(__file__).resolve().parents[1]
APP = (ROOT/'lib/app/app.dart').read_text()
NEWS = (ROOT/'lib/widgets/update_news_host.dart').read_text()

class StartupNews420(unittest.TestCase):
    def test_current_contract(self):
        validate(APP, NEWS)

    def test_formatting(self):
        validate(APP.replace('home: DiagnosticRecoveryHost(child: _StartupGate(onReady: _enableModuleRequests))', 'home: DiagnosticRecoveryHost(\n child: _StartupGate(\n onReady: _enableModuleRequests,\n ),\n )'), NEWS)

    def test_missing_startup_gate(self):
        with self.assertRaises(ValueError):
            validate(APP.replace('home: DiagnosticRecoveryHost(child: _StartupGate(onReady: _enableModuleRequests))', 'home: const HomeScreen()'), NEWS)

    def test_missing_callback(self):
        with self.assertRaises(ValueError):
            validate(APP.replace('onReady: _enableModuleRequests', 'onReady: () {}'), NEWS)

    def test_premature_module_callback(self):
        with self.assertRaises(ValueError):
            validate(APP.replace('if (mounted) widget.onReady();', 'if (mounted) {}'), NEWS)

    def test_missing_startup_loading(self):
        with self.assertRaises(ValueError):
            validate(APP.replace('completed == null || !_launchModeLoaded', 'false'), NEWS)

    def test_missing_reminder_callback(self):
        with self.assertRaises(ValueError):
            validate(APP.replace('onHandled: _checkPermissions', 'onHandled: null'), NEWS)

    def test_exclusive_mode(self):
        with self.assertRaises(ValueError):
            validate(APP.replace('transmitterExclusive: launchMode == AppLaunchMode.transmission', 'transmitterExclusive: false'), NEWS)

    def test_missing_finally_callback(self):
        with self.assertRaises(ValueError):
            validate(APP, NEWS.replace('widget.onHandled?.call();', ''))
