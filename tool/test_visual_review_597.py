"""Source contracts for visual review; device rendering is a separate test."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
def source(p): return (R/p).read_text()
class Visual597(unittest.TestCase):
    def test_simple_dialogs_scroll(self):
        for p in ('lib/widgets/object_filter_dialog.dart','lib/widgets/diagnostic_recovery_host.dart','lib/modules/meu_celular/energy_alert_settings.dart','lib/screens/storage_backup_screen.dart','lib/screens/data_usage_screen.dart'):
            self.assertRegex(source(p),r'AlertDialog\(\s*scrollable: true,')
    def test_filter_preserves_actions(self):
        s=source('lib/widgets/object_filter_dialog.dart')
        for marker in ('selectedGroups.isEmpty','toggle(item.key)','Navigator.pop(dialogContext','UaiSentinelaRadii.medium','UaiSentinelaSpacing.md'):
            self.assertIn(marker,s)
    def test_no_nested_scroll_on_discovery(self):
        s=source('lib/screens/multi_camera_screen_lan_discovery.dart')
        self.assertIn('ListView.builder(',s)
        self.assertIn('UaiSentinelaRadii.large',s)
        self.assertNotRegex(s,r'AlertDialog\(\s*scrollable: true,\s*insetPadding:')
    def test_shared_theme(self):
        s=source('lib/core/uaisentinela_design.dart')
        self.assertIn('insetPadding: const EdgeInsets.symmetric(',s)
        self.assertIn('horizontal: UaiSentinelaSpacing.md, vertical: UaiSentinelaSpacing.lg',s)
        self.assertEqual(source('lib/main.dart').count('UaiSentinelaTheme.build('),2)
    def test_transmitter_large_text(self):
        s=source('lib/screens/native_transmitter_screen.dart')
        for marker in ('height: largeText ? null : 73','mainAxisSize: MainAxisSize.min','onPressed: canUse ? _record','allowImplicitBack: false','canPop: false'):
            self.assertIn(marker,s)
    def test_native_widget_scroll_and_mirror(self):
        p='LauncherExternalWidget.kt'
        a=source('tool/android/launcher_home/'+p)
        self.assertEqual(a,source('android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/'+p))
        self.assertIn('setTitle("Redimensionar widget")\n            .setView(android.widget.ScrollView(ui.context)',a)
        self.assertIn('save(state.resize(id,',a)
    def test_special_media_keeps_original_inset(self):
        for p in ('events_screen_actions','remote_gallery_screen'):
            self.assertIn('insetPadding: const EdgeInsets.symmetric(horizontal: 40, vertical: 24)',source('lib/screens/'+p+'.dart'))
if __name__=='__main__': unittest.main()
