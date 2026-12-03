import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
M=R/'lib/modules/meu_celular'
T=R/'tool/android'
class PositionContracts(unittest.TestCase):
 def test_explicit_consent(self):
  s=(M/'remote_battery_screen.dart').read_text()
  self.assertLess(s.index('Enviar minha posição?'),s.index('Geolocator.getCurrentPosition'))
  self.assertIn('_host?.key != host.key',s)
  self.assertIn('myPhoneClearPosition',s)
 def test_ephemeral_session(self):
  s=(T/'meucelular/BatteryShareService.kt').read_text()
  for x in ['300_000L','pair?.get("key") == key','position = null','positionFor(key)?.let','SystemClock.elapsedRealtime() < it.expires']:
   self.assertIn(x,s)
 def test_local_map_only(self):
  s=(M/'remote_position_map.dart').read_text()
  self.assertIn('RetainedMbTilesTileProvider.fromPath',s)
  self.assertIn('pack.contains',s)
  self.assertNotIn('urlTemplate:',s)
  self.assertIn('provider?.release()',s)
 def test_native_templates(self):
  a=R/'android/app/src/main/kotlin/alsistemas/uaisentinela'
  for f in ['MainActivity.kt','meucelular/BatteryShareService.kt']:
   self.assertEqual((T/f).read_bytes(),(a/f).read_bytes())
if __name__=='__main__': unittest.main()
