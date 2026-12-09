"""Source-level contracts for stages 592–593; not Flutter rendering tests."""
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def screen(name):
    return (ROOT / 'lib/screens' / (name + '.dart')).read_text()

class VisualModules593(unittest.TestCase):
    def test_clock_build91(self):
        body = screen('clock_dashboard_screen').split('Widget build(BuildContext context) {')[-1]
        self.assertIn('body: ListView(', body)
        self.assertTrue(body.rstrip().endswith('      ]),\n    );\n  }\n}'))
        self.assertNotIn('      ])),\n    );', body)

    def test_shared_headers(self):
        for name in ('api_services_setup_screen', 'registered_api_keys_screen', 'partner_api_key_screen', 'google_maps_key_screen', 'gemini_map_settings_screen', 'storage_backup_screen', 'data_usage_screen', 'error_center_screen', 'system_health_screen', 'statistics_screen', 'events_screen', 'remote_gallery_screen', 'alerts_clips_screen'):
            with self.subTest(name=name):
                self.assertIn('UaiSentinelaModuleHeader(', screen(name))
        self.assertIn('allowImplicitBack: !widget.initialSetup', screen('api_services_setup_screen'))

    def test_credentials_and_backups(self):
        api = screen('api_services_setup_screen')
        for marker in ('_transferPlaintextKeys(exporting: true)', '_transferPlaintextKeys(exporting: false)', '_transferApiKeys(exporting: false)', 'RegisteredApiKeysScreen', 'showApiServiceGuide'):
            self.assertIn(marker, api)
        self.assertIn('_revealed.containsKey(id)', screen('registered_api_keys_screen'))
        for name, field in [('google_maps_key_screen', '_obscure'), ('gemini_map_settings_screen', '_obscure'), ('partner_api_key_screen', '_obscured')]:
            self.assertIn(f'bool {field} = true;', screen(name))
            self.assertIn(f'obscureText: {field}', screen(name))

    def test_cleanup_requires_confirmation(self):
        body = screen('storage_backup_screen').split('Future<void> _cleanup()')[1].split('Future<void> _run')[0]
        self.assertLess(body.index('confirmed != true'), body.index('_storage.cleanup(_policy)'))
        self.assertIn('finally', body)
        self.assertIn('_confirmRestore()', screen('storage_backup_screen'))

    def test_scroll_and_preserved_actions(self):
        for name, markers in {
            'error_center_screen': ['CustomScrollView(', 'SliverChildBuilderDelegate(', '_copyAll()', '_exportPerformance', '_CurrentStateGrid', '_AudioDiagnosticCard'],
            'events_screen': ['CustomScrollView(', 'ExpansionTile(', 'maintainState: true', '_requestDelete(event)', '_openEvent(event)'],
            'remote_gallery_screen': ['CustomScrollView(', 'SliverChildBuilderDelegate(', '_remoteRow(items[index])', '_localRow(files[index])', '_cancelTransfer'],
            'statistics_screen': ['_statistics.calculate(_history.events, period: _period)', 'ChoiceChip(', 'stats.byHour', 'stats.byObject', 'stats.byArea', 'stats.byCamera'],
            'data_usage_screen': ['MediaQuery.textScalerOf(context)', 'DataUsageService.formatBytes(item.$2.total)', 'Wrap(spacing: gap'],
        }.items():
            for marker in markers:
                self.assertIn(marker, screen(name), f'{name}: {marker}')

if __name__ == '__main__':
    unittest.main()
