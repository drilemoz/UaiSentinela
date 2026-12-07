from pathlib import Path
import unittest
from xml.etree import ElementTree as ET
R=Path(__file__).resolve().parents[1]; T=R/'tool/android'; A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela'
class BatteryContinuity447(unittest.TestCase):
    def test_manifest_scope(self):
        root=ET.parse(R/'tool/AndroidManifest.xml').getroot(); ns='{http://schemas.android.com/apk/res/android}'
        services={e.get(ns+'name'):e for e in root.findall('application/service')}
        self.assertEqual(services['.meucelular.BatteryWatchService'].get(ns+'stopWithTask'),'false')
        self.assertEqual(services['.meucelular.BatteryShareService'].get(ns+'stopWithTask'),'true')
        self.assertEqual(services['.meucelular.BatteryWatchService'].get(ns+'exported'),'false')
    def test_explicit_consent_and_stop(self):
        s=(T/'meucelular/BatteryWatchService.kt').read_text()
        self.assertLess(s.index('setRequested(context, true)'),s.index('context.startForegroundService'))
        self.assertLess(s.index('val saved = setRequested(context, false)'),s.index('context.stopService(intent)'))
        self.assertIn('return if (continuous) START_STICKY else START_NOT_STICKY',s)
        self.assertIn('intent?.action == STOP',s)
        self.assertIn('if (continuous) setRequested(this@BatteryWatchService, false)',s)
        self.assertIn('if (activeTestId != null)',s[s.index('override fun onTaskRemoved'):])
        for token in ('AlarmManager','WakeLock','BOOT_COMPLETED','BatteryShareService'):
            self.assertNotIn(token,s)
    def test_reuse(self):
        s=(T/'launcher_home/LauncherEnergyDialog.kt').read_text()
        for token in ('BatteryWatchService.status(activity)','BatteryWatchService.requestStart(activity)','BatteryWatchService.requestStop(activity)','Retomar monitoramento','setPositiveButton("Ativar")'):
            self.assertIn(token,s)
        self.assertNotIn('Handler(',s)
        m=(T/'MainActivity.kt').read_text()
        for token in ('BatteryWatchService.status(this)','BatteryWatchService.requestStart(this)','BatteryWatchService.requestStop(this)','BatteryWatchService.requested(this)'):
            self.assertIn(token,m)
    def test_ui_interrupted(self):
        s=(R/'lib/modules/meu_celular/battery_watch_tile.dart').read_text()
        for token in ('myPhoneWatchDetails','Retomar monitoramento','_requested','_testActive','_restricted','_notifications'):
            self.assertIn(token,s)
    def test_native_mirrors(self):
        for f in ('meucelular/BatteryWatchService.kt','meucelular/BatteryWatchPolicy.kt','launcher_home/LauncherEnergyDialog.kt','MainActivity.kt'):
            self.assertEqual((T/f).read_bytes(),(A/f.replace('launcher_home/','launcher/')).read_bytes())
        self.assertEqual((R/'tool/AndroidManifest.xml').read_bytes(),(R/'android/app/src/main/AndroidManifest.xml').read_bytes())
