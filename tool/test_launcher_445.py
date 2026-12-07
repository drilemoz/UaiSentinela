from pathlib import Path
import unittest

R = Path(__file__).resolve().parents[1]
T = R/'tool/android'
A = R/'android/app/src/main/kotlin/alsistemas/uaisentinela'

class SharedTelemetry445(unittest.TestCase):
    def test_native_mirrors(self):
        for path in ('meucelular/RecentTelemetry.kt', 'meucelular/SharedDeviceResources.kt', 'meucelular/BatteryReader.kt', 'MainActivity.kt', 'launcher_home/LauncherWidgetStrip.kt', 'launcher_home/LauncherActivity.kt', 'launcher_home/LauncherEnergyDialog.kt'):
            self.assertEqual((T/path).read_bytes(), (A/path.replace('launcher_home/', 'launcher/')).read_bytes())
        self.assertIn('tool/android/meucelular/', (R/'tool/bootstrap_android.sh').read_text())

    def test_single_device_reader(self):
        resources = (T/'meucelular/SharedDeviceResources.kt').read_text()
        for marker in ('ActivityManager.MemoryInfo()', 'manager.getMemoryInfo(info)', 'info.availMem in 0L..info.totalMem', 'StatFs(app.filesDir.absolutePath)', 'stat.availableBytes in 0L..stat.totalBytes', '2_000L', 'SystemClock::elapsedRealtime', 'getOrNull()'):
            self.assertIn(marker, resources)
        strip = (T/'launcher_home/LauncherWidgetStrip.kt').read_text()
        main = (T/'MainActivity.kt').read_text()
        for source in (strip, main):
            self.assertIn('SharedDeviceResources.snapshot(', source)
            self.assertNotIn('ActivityManager.MemoryInfo()', source)
            self.assertNotIn('StatFs(', source)
        self.assertIn('processMemory.totalPss.toLong() * 1024L', main)

    def test_only_ui_reuses_battery_sample(self):
        reader = (T/'meucelular/BatteryReader.kt').read_text()
        for marker in ('1_000L', 'recent.read(force = true)', 'fun sharedSnapshot', 'recent.clear()', 'put("elapsedMs", SystemClock.elapsedRealtime())', 'put("updatedMs", System.currentTimeMillis())'):
            self.assertIn(marker, reader)
        for name in ('BatteryWatchService.kt','BatteryShareService.kt'):
            source = (T/'meucelular'/name).read_text()
            self.assertIn('BatteryReader.snapshot(', source)
            self.assertNotIn('sharedSnapshot', source)
        main = (T/'MainActivity.kt').read_text()
        self.assertIn('result.success(BatteryReader.snapshot(this))', main)
        self.assertIn('val energy = BatteryReader.sharedSnapshot(this)', main)
        home = (T/'launcher_home/LauncherActivity.kt').read_text()
        self.assertIn('if (forceBattery) BatteryReader.snapshot(this) else BatteryReader.sharedSnapshot(this)', home)
        self.assertIn('refreshTelemetry(forceBattery = true)', home)

    def test_full_module_reused(self):
        home = (T/'launcher_home/LauncherActivity.kt').read_text()
        dialog = (T/'launcher_home/LauncherEnergyDialog.kt').read_text()
        self.assertIn('{ openModule(LauncherModule.DEVICE) }', home)
        self.assertIn('dialog.dismiss(); openDevice()', dialog)
        self.assertIn('Abrir Meu celular', dialog)
        self.assertNotIn('Handler(', dialog)

    def test_no_stale_or_background_work(self):
        cache = (T/'meucelular/RecentTelemetry.kt').read_text()
        self.assertIn('@Synchronized fun read', cache)
        self.assertIn('now >= previous.at && now - previous.at < maxAgeMs', cache)
        self.assertLess(cache.index('entry = null'), cache.index('return load()'))
        for name in ('RecentTelemetry.kt','SharedDeviceResources.kt'):
            for token in ('Handler(', 'Executors.', 'startService(', 'registerReceiver('):
                self.assertNotIn(token, (T/'meucelular'/name).read_text())
