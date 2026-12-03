import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]; T=R/'tool/android/meucelular'; M=R/'lib/modules/meu_celular'
class BackgroundEnergyContracts(unittest.TestCase):
 def test_bounded_private_storage(self):
  s=(T/'BatteryArchive.kt').read_text()
  for token in ('context.filesDir','128 * 1024L','MAX_TESTS = 40','log.renameTo(previous)','tests(context).drop(MAX_TESTS)','UUID.randomUUID()'):
   self.assertIn(token,s)
  self.assertNotIn('"position"',s)
 def test_native_run_termination(self):
  s=(T/'BatteryWatchService.kt').read_text()
  for token in ('SystemClock.elapsedRealtime() >= testDeadline','BatteryArchive.begin','BatteryArchive.record','BatteryArchive.end','START_NOT_STICKY','stopSelf()'):
   self.assertIn(token,s)
 def test_ui_consent(self):
  s=(M/'background_energy_screen.dart').read_text()
  self.assertLess(s.index('Iniciar teste em segundo plano?'),s.index("'myPhoneTestStart'"))
  self.assertIn('maxGapMs: 30000',s)
  self.assertIn('Cobertura de corrente',s)
  self.assertIn('myPhoneClearEnergyLog',s)
 def test_template(self):
  a=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/meucelular'
  for file in ('BatteryArchive.kt','BatteryWatchService.kt'):
   self.assertEqual((T/file).read_bytes(),(a/file).read_bytes())
if __name__=='__main__': unittest.main()
