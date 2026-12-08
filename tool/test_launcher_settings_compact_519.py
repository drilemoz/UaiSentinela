"""Static regression contracts: actual UI geometry still needs Flutter/device tests."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
def read(name): return (R/name).read_text()
class Settings519(unittest.TestCase):
    def test_shared_access(self):
        flutter=read('lib/screens/settings_screen.dart')
        self.assertIn("settings ? 'openLauncherSettings' : 'openPreview'",flutter)
        self.assertIn('_openLauncher(context, settings: true)',flutter)
        main=read('tool/android/MainActivity.kt')
        self.assertIn('target.putExtra("open_launcher_settings", true)',main)
        self.assertEqual(main,read('android/app/src/main/kotlin/alsistemas/uaisentinela/MainActivity.kt'))
        home=read('tool/android/launcher_home/LauncherActivity.kt')
        self.assertIn('26 -> openModule(LauncherModule.SETTINGS)',home)
        self.assertIn('intent.removeExtra("open_launcher_settings")\n            returnToWorkspace()\n            showLauncherSettings()',home)
        self.assertEqual(home,read('android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherActivity.kt'))
    def test_compact_actions(self):
        style=read('lib/widgets/compact_action_style.dart')
        self.assertIn('Size(48, 48)',style)
        self.assertIn('MaterialTapTargetSize.padded',style)
        screen=read('lib/screens/partner_api_key_screen.dart')
        for marker in ('_save','_paste','_copy','_remove','_service.test(widget.provider)','showApiServiceHelp(context, _help)'):
            self.assertIn(marker,screen)
        self.assertEqual(screen.count('Wrap(spacing: 4, runSpacing: 2'),2)
        self.assertEqual(screen.count('style: compactActionStyle'),6)
    def test_dialog_actions(self):
        s=read('lib/screens/api_service_help.dart')
        for marker in ("IconButton(tooltip: 'Fechar'", "'Testar previsão'", "'Site oficial'",'actionsOverflowButtonSpacing: 2','testOpenMeteoConnection()'):
            self.assertIn(marker,s)
        self.assertEqual(s.count('style: compactActionStyle'),2)
    def test_clock_brazilian_and_responsive(self):
        s=read('lib/screens/clock_dashboard_screen.dart')
        for marker in ('${_two(local.day)}/${_two(local.month)}/${local.year}',"'Terça-feira'", "'dezembro'", 'MediaQuery.textScalerOf(context)', 'Wrap(spacing: 6, runSpacing: 6', 'width: width', '_fullDate(_now)', 'take(6)'):
            self.assertIn(marker,s)
        self.assertNotIn('scrollDirection: Axis.horizontal',s)
        self.assertNotIn('formatCompactDate',s)
        self.assertNotIn('formatFullDate',s)
if __name__=='__main__':unittest.main()
