"""Static migration contracts; not a substitute for UI instrumentation."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Design590(unittest.TestCase):
    def test_fixed_headers(self):
        for name in ['LauncherClockDialog.kt','LauncherEnergyDialog.kt','LauncherSyncCenter.kt']:
            s=(L/name).read_text()
            self.assertIn('addView(header, LinearLayout.LayoutParams(-1, -2))',s)
            self.assertIn('LauncherDesign.SCREEN_MARGIN_DP',s)
            self.assertLess(s.index('addView(header, LinearLayout.LayoutParams(-1, -2))'), s.index('addView(scroll, LinearLayout.LayoutParams' if name=='LauncherSyncCenter.kt' else 'addView(ScrollView(activity).apply'))
    def test_editors_cancel_draft(self):
        for name in ['LauncherClockEditors.kt','LauncherWidgetSettings.kt','LauncherGestureSettings.kt']:
            s=(L/name).read_text()
            self.assertIn('.setCustomTitle(ui.dialogHeader(',s)
            self.assertIn('{ dialog.dismiss() }',s)
            self.assertIn('.setPositiveButton("Salvar"',s)
            self.assertIn('.setNegativeButton("Cancelar"',s)
    def test_metrics_responsive(self):
        s=(R/'lib/modules/meu_celular/meu_celular_screen.dart').read_text()
        ui=(R/'lib/modules/meu_celular/energy_ui.dart').read_text()
        self.assertIn('EnergyGrid(children:',s)
        self.assertIn('MediaQuery.textScalerOf(context).scale(14)',ui)
        self.assertIn('return Wrap(spacing: 8, runSpacing: 8',ui)
        self.assertNotIn('mainAxisExtent: 110',s)
        n=(L/'LauncherEnergyDialog.kt').read_text()
        self.assertIn('if (stacked) orientation = LinearLayout.VERTICAL',n)
        self.assertIn('reading.details.toMap()',n)
    def test_flutter_headers(self):
        files=['screens/clock_dashboard_screen.dart','screens/al_sync_qr_screen.dart']+['modules/meu_celular/'+n for n in ['meu_celular_screen.dart','background_energy_screen.dart','remote_battery_screen.dart','remote_energy_history_screen.dart','remote_position_map.dart']]
        for name in files:
            s=(R/'lib'/name).read_text()
            self.assertIn('UaiSentinelaModuleHeader(title:',s)
            self.assertNotIn('appBar: AppBar(',s)
    def test_widget_overlay(self):
        s=(L/'LauncherWidgetGridEditor.kt').read_text()
        for token in ['LauncherDesign.CARD_RADIUS_DP','LauncherDesign.TOUCH_DP','control("Cancelar", false) { onCancel() }','control("Salvar", true) { onSave(selected) }','Policy.snap(']: self.assertIn(token,s)
    def test_mirrors(self):
        for n in ['LauncherSettingsUi.kt','LauncherClockEditors.kt','LauncherWidgetSettings.kt','LauncherGestureSettings.kt','LauncherClockDialog.kt','LauncherEnergyDialog.kt','LauncherSyncCenter.kt','LauncherWidgetGridEditor.kt']:
            self.assertEqual((L/n).read_bytes(),(A/n).read_bytes())
