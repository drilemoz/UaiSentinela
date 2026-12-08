"""External widget resize contracts; actual rendering needs Android instrumentation."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher428(unittest.TestCase):
    def setUp(self): self.s=(L/'LauncherExternalWidget.kt').read_text()
    def test_provider_dimensions(self):
        for marker in ('provider.minHeight / density','provider.minResizeHeight / density','Build.VERSION.SDK_INT >= 31','provider.maxResizeHeight / density','AppWidgetProviderInfo.RESIZE_VERTICAL','bounds(provider).initial'):
            self.assertIn(marker,self.s)
    def test_explicit_save(self):
        s=self.s.split('private fun resizeDialog(')[1].split('private fun pick()')[0]
        for marker in ('SeekBar(ui.context)','setNegativeButton("Cancelar", null)','setNeutralButton("Padrão", null)','range.initial - range.minimum','state.record(id) != null','currentRange.adjustable','save(state.resize(id, currentRange.clamp','render(force = true)'):
            self.assertIn(marker,s)
        self.assertEqual(s.count('save(state.resize('),1)
    def test_fixed_widget_and_actual_size(self):
        for marker in ('range?.adjustable == true','provider?.let { bounds(it).clamp(record.height) }','widget.updateAppWidgetSize','width != lastWidth || height != lastHeight'):
            self.assertIn(marker,self.s)
    def test_mirror_and_history(self):
        for name in ('LauncherExternalWidget.kt','LauncherExternalWidgetPolicy.kt'):
            self.assertEqual((L/name).read_bytes(),(R/'tool/android/launcher_home'/name).read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release428,\n  _release427,'),2)
