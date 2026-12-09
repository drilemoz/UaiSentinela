"""Regression contracts for launcher-first entry and clean workspace (Android runtime pending)."""
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
A='{http://schemas.android.com/apk/res/android}'
class Launcher422(unittest.TestCase):
    def test_separate_home_and_launcher_filters(self):
        root=ET.parse(R/'android/app/src/main/AndroidManifest.xml').getroot()
        activities=root.findall('application/activity')
        entries=[]
        for act in activities:
            for f in act.findall('intent-filter'):
                cats={c.get(A+'name') for c in f.findall('category')}
                if 'android.intent.category.LAUNCHER' in cats:
                    entries.append(act.get(A+'name'))
                if 'android.intent.category.HOME' in cats:
                    self.assertEqual(act.get(A+'name'),'.launcher.LauncherActivity')
                    self.assertEqual(cats,{'android.intent.category.HOME','android.intent.category.DEFAULT'})
        self.assertEqual(entries,['.launcher.LauncherActivity'])
        self.assertTrue(any(c.get(A+'name')=='android.intent.category.HOME' for c in root.findall('queries/intent/category')))
    def test_home_resolved_not_only_role(self):
        s=(L/'LauncherActivity.kt').read_text()
        for marker in ('resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)', 'PackageManager.MATCH_DEFAULT_ONLY', 'resolved == expected', 'ComponentName(this, LauncherActivity::class.java)', 'status.resolved != null', 'status.roleHeld', '14 -> showHomeDiagnostics()', 'openHomeSettings()'):
            self.assertIn(marker,s)
    def test_back_and_reentry(self):
        s=(L/'LauncherActivity.kt').read_text()
        for marker in ('LauncherBackApi33.register(this) { handleBack() }','updateBackCallback(true)','updateBackCallback(false)','LauncherHomePolicy.mayFinishPreview(homeIntentSeen, status.roleHeld','finishPreview','intent.hasCategory(Intent.CATEGORY_LAUNCHER)','setIntent(intent)'):
            self.assertIn(marker,s)
        self.assertNotIn('else super.onBackPressed()',s)
    def test_clean_default_and_legacy_option(self):
        s=(L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherDockRenderer.kt').read_text(); a=(L/'LauncherAppearance.kt').read_text(); d=(L/'LauncherAppearanceDialog.kt').read_text()
        s += (L/'LauncherWindowLayout.kt').read_text()
        for marker in ('val desktop: Boolean = true','getBoolean("desktop", true)','putBoolean("desktop", desktop)'):self.assertIn(marker,a)
        self.assertIn('desktop.isChecked',d)
        for marker in ('hero.visibility = if (appearance.desktop) View.GONE','appearance.showBattery && !appearance.desktop','actions.visibility = if (appearance.desktop) View.GONE','heading.visibility = if (appearance.desktop || drawer) View.GONE','sectionRow.visibility = if (appearance.desktop && !drawer && !organizing) View.GONE','(!appearance.desktop || organizing) && stored.size','13 -> { showDrawer(false); setOrganizing(true) }','!appearance().desktop && activity.resources.configuration.orientation','homePanel.addView(externalWidget.view','LauncherSettingsMenu.show(this, design'):
            self.assertIn(marker,s)
    def test_monitor_icon_routes_explicitly(self):
        a=(L/'LauncherApps.kt').read_text();s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('LauncherApp(ComponentName(context, MainActivity::class.java), "Sentinela")',a)
        self.assertIn('if (info.packageName == context.packageName) return@mapNotNull null',a)
        self.assertIn('if (app.component == ComponentName(this, MainActivity::class.java)) openSentinela()',s)
        self.assertIn('launchApp(app, origin)',s)
        self.assertIn('launchApp(app, "dock")',s)
        self.assertIn('launchApp(it, "home_folder")',s)
        self.assertIn('if (app.folder != null) return',s)
        self.assertIn('if (app != null) onLaunch(app)', (L/'LauncherFolderDialogs.kt').read_text())
        self.assertIn('LauncherModuleRequest.clear()',s)
    def test_history_mirrors(self):
        for p in L.glob('*.kt'):self.assertEqual(p.read_bytes(),(R/'tool/android/launcher_home'/p.name).read_bytes())
        self.assertEqual((R/'tool/AndroidManifest.xml').read_bytes(),(R/'android/app/src/main/AndroidManifest.xml').read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release422,\n  _release421,'),2)
