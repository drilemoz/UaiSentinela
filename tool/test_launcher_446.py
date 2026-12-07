"""Static integration contracts; Android persistence must be tested on-device."""
import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
N = R/'tool/android'
class Diagnostic446(unittest.TestCase):
    def test_session_keys(self):
        s = (N/'AppDiagnostics.kt').read_text()
        self.assertIn('putString(DiagnosticPolicy.fatalKey(session)', s)
        self.assertIn('putString(DiagnosticPolicy.uiKey(session), checkpoint)', s)
        self.assertIn('oldUi[DiagnosticPolicy.uiKey(priorId)]', s)
        self.assertIn('DiagnosticPolicy.isPriorFatalKey(it, session)', s)
        self.assertNotIn('remove("fatal")', s)
    def test_persist_before_delete_and_block(self):
        s = (N/'AppDiagnostics.kt').read_text()
        self.assertIn('if (persisted) clearRecoveredEvidence()', s)
        self.assertIn('if (session.isEmpty() || recoveryBlocked) return', s)
        self.assertIn('if (recoveryBlocked || recoveryNeedsSaving)', s)
        self.assertIn('if (persistenceOk) clearRecoveredUi()', s)
        self.assertIn('recoveredFatalKeys.forEach { edit.remove(it) }', s)
    def test_shared_route_and_state(self):
        a = (N/'launcher_home/LauncherActivity.kt').read_text()
        self.assertIn('21 -> openModule(LauncherModule.DIAGNOSTICS)', a)
        self.assertIn('AppDiagnostics.homeState(', a)
        s = (N/'AppDiagnostics.kt').read_text()
        self.assertIn('.put("home", json(homeSnapshot))', s)
        self.assertIn('changingConfig=${activity.isChangingConfigurations}', s)
        self.assertIn('recuperação incompleta', (R/'lib/services/diagnostic_report_service.dart').read_text().lower())
    def test_mirrors(self):
        for name in ('AppDiagnostics.kt', 'DiagnosticPolicy.kt', 'launcher_home/LauncherActivity.kt', 'launcher_home/LauncherDiagnostics.kt'):
            self.assertEqual((N/name).read_bytes(), (R/'android/app/src/main/kotlin/alsistemas/uaisentinela'/name.replace('launcher_home/', 'launcher/')).read_bytes())
