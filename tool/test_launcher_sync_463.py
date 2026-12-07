from pathlib import Path
import re, unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class InventorySync463(unittest.TestCase):
    def test_explicit_selection(self):
        c=(T/'LauncherSyncCenter.kt').read_text()
        self.assertIn('booleanArrayOf(false, false, false, false, false, false, false)',c)
        self.assertIn('if (!selected[5]) { confirmReport(null);',c)
        self.assertIn('LauncherApps.load(activity).distinctBy { it.component.packageName }',c)
        self.assertIn('val picks = BooleanArray(catalog.size)',c)
        self.assertIn('packages.filterIndexed { i, _ -> picks[i] }',c)
        self.assertIn('confirmReport(sample)',c)
        self.assertIn('setPositiveButton("Confirmar")',c)
        self.assertIn('if (preview.isNotEmpty()) addView(label(preview.trim()',c)
        self.assertIn('items.getJSONObject(it).optString("label")',c)
        self.assertIn('$appPreview',c)
    def test_contract(self):
        s=(T/'LauncherSyncClient.kt').read_text().split('fun previewApplications(',1)[1].split('data class ReportReceipt',1)[0]
        self.assertEqual(set(re.findall(r'\.put\("(\w+)"',s)),{'packageName','label','versionName','versionCode','consent','items','truncated'})
        for mark in ('packages.distinct().size == packages.size','packages.sorted().forEach','pm.getPackageInfo(name, 0)','safeText(label, 80)','safeText(info.versionName, 40)','9_007_199_254_740_991L','<= 24576','names != packages.sorted()'):
            self.assertIn(mark,s)
        self.assertNotIn('getInstalledPackages',s)
    def test_retry_and_size(self):
        s=(T/'LauncherSyncClient.kt').read_text()
        self.assertIn('pending.has("applications") != (applications != null)',s)
        self.assertIn('pending.getJSONObject("applications").toString() != applications.toString()',s)
        self.assertIn('if (applications != null) it.put("applications", applications)',s)
        self.assertIn('require(bytes.size <= if (route == "report") 32768 else 2048)',s)
        self.assertIn('require(encrypted.size <= 65536)',s)
        self.assertIn('require(bytes.size in 1..65536)',s)
    def test_mirror(self):
        for n in ('LauncherSyncClient.kt','LauncherSyncCenter.kt'):
            self.assertEqual((T/n).read_bytes(),(A/n).read_bytes())
