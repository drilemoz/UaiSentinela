from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class ResourcesSync458(unittest.TestCase):
    def test_manual_opt_in_and_retry(self):
        c=(T/'LauncherSyncCenter.kt').read_text(); s=(T/'LauncherSyncClient.kt').read_text()
        self.assertIn('booleanArrayOf(false, false, false, false, false, false, false)',c)
        self.assertIn('selected[0], selected[1], selected[2]',c)
        self.assertIn('setPositiveButton("Confirmar")',c)
        self.assertIn('if (shareResources) it.put("resources", resourceSnapshot(context))',s)
        self.assertIn('pending.has("resources") != shareResources',s)
    def test_resource_contract(self):
        s=(T/'LauncherSyncClient.kt').read_text().split('private fun resourceSnapshot(',1)[1].split('private fun post(',1)[0]
        for k in ('consent','ramTotalBytes','ramAvailableBytes','storageTotalBytes','storageAvailableBytes','cpuCores','cpuModel'):
            self.assertIn(f'.put("{k}"',s)
        for marker in ('SharedDeviceResources.snapshot(context)','1L shl 50','0L..total','Build.VERSION.SDK_INT >= Build.VERSION_CODES.S','1..256','JSONObject.NULL'):
            self.assertIn(marker,s)
        self.assertNotIn('Build.SERIAL',s)
    def test_mirrors_and_no_permissions(self):
        for n in ('LauncherSyncCenter.kt','LauncherSyncClient.kt'):
            self.assertEqual((T/n).read_bytes(),(A/n).read_bytes())
        self.assertEqual((R/'tool/android/meucelular/SharedDeviceResources.kt').read_bytes(),(A.parent/'meucelular/SharedDeviceResources.kt').read_bytes())
