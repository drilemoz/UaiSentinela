"""External widget integration contracts (not Android instrumentation)."""
from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1]
L = ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher419(unittest.TestCase):
    def test_system_binding_and_configuration(self):
        s=(L/'LauncherExternalWidget.kt').read_text()
        for marker in ('AppWidgetHost(activity, Policy.HOST_ID)', 'manager.installedProviders', 'WIDGET_CATEGORY_HOME_SCREEN', 'host.allocateAppWidgetId()', 'manager.bindAppWidgetIdIfAllowed', 'ACTION_APPWIDGET_BIND', 'EXTRA_APPWIDGET_PROVIDER', 'host.startAppWidgetConfigureActivityForResult', 'Activity.RESULT_OK', 'host.createView'):
            self.assertIn(marker,s)
    def test_journal_and_cleanup(self):
        s=(L/'LauncherExternalWidget.kt').read_text()
        s += (L/'LauncherExternalWidgetJournal.kt').read_text()
        for marker in ('AtomicFile(File(activity.noBackupFilesDir', 'journal.finishWrite', 'journal.failWrite', 'host.appWidgetIds', 'Policy.orphans', 'host.deleteAppWidgetId', 'Policy.accepts', 'it.provider.flattenToString() == record.provider', 'if (!save(state.copy(transaction = Policy.State())))'):
            self.assertIn(marker,s)
    def test_lifecycle(self):
        s=(L/'LauncherActivity.kt').read_text()
        for marker in ('externalWidget.onStart()', 'externalWidget.onStop()', 'externalWidget.destroy()', 'externalWidget.onResult(requestCode, resultCode, data)', 'externalWidget.setDrawer(drawer)', 'homePanel.addView(externalWidget.view', '11 -> { showDrawer(false); externalWidget.manage() }'):
            self.assertIn(marker,s)
        h=(L/'LauncherExternalWidget.kt').read_text()
        self.assertIn('host.startListening()',h); self.assertIn('host.stopListening()',h)
        self.assertIn('widget.updateAppWidgetSize',h); self.assertNotIn('postDelayed',h)
    def test_permission_and_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(ROOT/'tool/android/launcher_home'/p.name).read_bytes())
        m=ROOT/'android/app/src/main/AndroidManifest.xml'
        self.assertIn('android.permission.BIND_APPWIDGET',m.read_text())
        self.assertEqual(m.read_bytes(),(ROOT/'tool/AndroidManifest.xml').read_bytes())
    def test_history(self):
        self.assertEqual((ROOT/'lib/screens/app_info_history_panels.dart').read_text().count('_release419,\n  _release418,'),2)
