"""Static wiring; Android UI and AppWidgetHost require device verification."""
from pathlib import Path
import unittest
L=Path(__file__).resolve().parent/'android/launcher_home'
class WidgetClock499(unittest.TestCase):
    def test_clock_model_persistence(self):
        n=(L/'LauncherNames.kt').read_text(); p=(L/'LauncherClockPolicy.kt').read_text()
        self.assertIn('string("clock_model", "classic")',n)
        self.assertIn('.putString("clock_model", s.model)',n)
        self.assertIn('"clock_model" -> value in models',p)
        self.assertIn('LauncherClockStylePolicy.valid(key, value)',(L/'LauncherBackupPolicy.kt').read_text())
    def test_clock_frame_preview_and_home(self):
        a=(L/'LauncherClockEditors.kt').read_text(); p=(L/'LauncherClockPreview.kt').read_text()
        self.assertIn('LauncherClockStylePolicy.frame(style.model, time.currentTextColor)',(L/'LauncherClockRenderer.kt').read_text())
        self.assertIn('!editing && appliedClockFrame != frame',(L/'LauncherClockRenderer.kt').read_text())
        self.assertIn('LauncherClockStylePolicy.frame(style.model,',p)
        self.assertIn('listOf(model, font, color, format, date)',a)
        self.assertIn('model.setSelection(0)',a)
    def test_widget_result_and_reuse(self):
        a=(L/'LauncherExternalWidget.kt').read_text()
        self.assertIn('Policy.ResultAction.IGNORE -> return true',a)
        self.assertIn('Policy.ResultAction.CANCEL -> { clearPending(); return true }',a)
        self.assertIn('val widget = reused ?: provider?.let',a)
        self.assertIn('if (reused != null) return@forEach',a)
        self.assertIn('render(retryMissing = true)',a)
        self.assertIn('if (this.drawer == drawer) return',a)
        self.assertIn('Retomar adição pendente',a)
        self.assertIn('Tentar carregar novamente',a)
