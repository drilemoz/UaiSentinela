import unittest
from pathlib import Path
from xml.etree import ElementTree as ET
R=Path(__file__).resolve().parents[1]; T=R/'tool/android'; M=R/'lib/modules/meu_celular'
class OfflineStabilizationContracts(unittest.TestCase):
 def test_remote_history_opt_in(self):
  s=(M/'remote_battery_screen.dart').read_text(); h=(M/'remote_energy_history.dart').read_text()
  for token in ('bool _recordHistory = false','_recordHistory = false;','Duration(seconds: 30)','if (!_recordHistory','ModalRoute.of(context)?.isCurrent != true'):
   self.assertIn(token,s)
  self.assertIn('capacity = 500',h); self.assertIn('temp.rename(file.path)',h)
  for forbidden in ("'position'", "'key'", "'host'", "'port'"):
   self.assertNotIn(forbidden,h)
 def test_alert_settings_limits(self):
  s=(T/'MainActivity.kt').read_text(); p=(T/'meucelular/BatteryAlertPolicy.kt').read_text()
  self.assertIn('require(low in 5..40 && hot in 35..60)',s)
  self.assertIn('lowLimit + 5',p); self.assertIn('hotLimit - 3',p)
 def test_export_file_and_allowlist(self):
  s=(T/'MainActivity.kt').read_text(); e=(M/'energy_export.dart').read_text()
  self.assertIn('FLAG_GRANT_READ_URI_PERMISSION',s); self.assertIn('content.toByteArray(Charsets.UTF_8).size <= 500_000',s)
  self.assertIn('Intent.createChooser(share',s)
  self.assertIn('row.containsKey(field)',e)
  for f in ("'key'", "'position'", "'latitude'", "'longitude'"):
   self.assertNotIn(f,e)
  self.assertIn('energy_exports/',(T/'uaisentinela_update_file_paths.xml').read_text())
 def test_templates_and_release_workflow(self):
  a=R/'android/app/src/main/kotlin/alsistemas/uaisentinela'
  for f in ('MainActivity.kt','meucelular/BatteryAlertPolicy.kt','meucelular/BatteryWatchService.kt','meucelular/BatteryArchive.kt','meucelular/BatteryShareService.kt'):
   self.assertEqual((T/f).read_bytes(),(a/f).read_bytes())
  self.assertEqual((T/'uaisentinela_update_file_paths.xml').read_bytes(),(R/'android/app/src/main/res/xml/uaisentinela_update_file_paths.xml').read_bytes())
  wf=(R/'.github/workflows/android-apk.yml').read_text()
  for abi in ('armeabi-v7a','arm64-v8a','universal','x86_64'):
   self.assertIn(abi,wf)
 def test_legacy_lab_export(self):
  self.assertIn("_exportReports('csv')",(M/'meu_celular_screen.dart').read_text())
if __name__=='__main__': unittest.main()
