import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
def src(path): return (R / 'lib' / path).read_text()
class Visual596(unittest.TestCase):
    def test_map_header_and_map_surface(self):
        for name in ('trip_planning_screen','offline_area_selection_screen','gemini_map_assistant_screen'):
            self.assertIn('UaiSentinelaModuleHeader(',src('screens/'+name+'.dart'))
        self.assertNotIn('appBar: AppBar(',src('screens/map_workspace_shell.dart'))
        self.assertIn('FlutterMap(',src('screens/offline_area_selection_screen.dart'))
    def test_route_actions(self):
        s=src('widgets/map_route_preview_card.dart')
        for marker in ('onPressed: onShowRoute','onPressed: onSave','onPressed: onPlan','onPressed: onStart','onChoose(index)','onPressed: onClose','UaiSentinelaSpacing.touch','UaiSentinelaRadii.medium'):
            self.assertIn(marker,s)
    def test_camera_actions_and_accessibility(self):
        s=src('screens/multi_camera_screen.dart')
        for marker in ('UaiSentinelaModuleHeader(', 'largeText ? 1', 'MediaQuery.textScalerOf(context)', 'onScanPhone: _scanPhoneQr','onScanNetwork: _scanLocalNetwork','onDelete:'):
            self.assertIn(marker,s)
        self.assertIn('UaiSentinelaSpacing.touch',src('screens/multi_camera_screen_components.dart'))
    def test_fullscreen_and_transmission(self):
        s=src('screens/monitor_screen.dart')
        for marker in ('appBar: _fullscreen || landscape','_buildFullscreen(context)','_buildLandscape(context','_StatusDot(','UaiSentinelaModuleHeader('): self.assertIn(marker,s)
        s=src('screens/native_transmitter_screen.dart')
        for marker in ('canPop: false','allowImplicitBack: false','onPressed: _changeMode','_showPairing(url)'): self.assertIn(marker,s)
    def test_dialog_and_header(self):
        self.assertIn('UaiSentinelaRadii.large',src('widgets/map_centered_dialog.dart'))
        self.assertIn('UaiSentinelaRadii.large',src('screens/multi_camera_screen_editor.dart'))
        self.assertIn('MediaQuery.textScalerOf(context)',src('widgets/uaisentinela_ui.dart'))
if __name__=='__main__': unittest.main()
