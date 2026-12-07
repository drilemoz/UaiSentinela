"""Widget picker source contracts; UI and provider resource loading need Android."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher437(unittest.TestCase):
    def setUp(self):
        self.host=(L/'LauncherExternalWidget.kt').read_text()
        self.picker=(L/'LauncherWidgetPickerAdapter.kt').read_text()
    def test_names_and_selection(self):
        pick=self.host.split('private fun pick()')[1].split('private fun add(')[0]
        for x in ('provider.loadLabel(activity.packageManager)','LauncherWidgetPreviewPolicy.label(name)','WIDGET_CATEGORY_HOME_SCREEN','sortedBy','this.adapter = adapter','adapter.providerAt(index)','dialog.dismiss(); add(provider)'):
            self.assertIn(x,pick)
        for x in ('packageName','shortClassName','distinctBy','allocateAppWidgetId','setItems('):
            self.assertNotIn(x,pick)
    def test_preview_fallback(self):
        for x in ('provider.loadPreviewImage','provider.loadIcon','Sem prévia','FIT_CENTER','PreviewPolicy.fit','Bitmap.Config.ARGB_8888','DENSITY_LOW'):
            self.assertIn(x,self.picker)
        self.assertNotIn('AppWidgetHost',self.picker)
    def test_bounded_background(self):
        for x in ('ThreadPoolExecutor(1, 1','PreviewPolicy.QUEUE_LIMIT','PreviewPolicy.CACHE_BYTES','allocationByteCount','executor.submit','WeakReference(row)','it.token === token','row.task?.cancel(true)','executor.purge()','main.post'):
            self.assertIn(x,self.picker)
    def test_close(self):
        for x in ('pickerDialog?.dismiss()','setOnDismissListener','adapter.close()','dialog.dismiss(); add(provider)'):
            self.assertIn(x,self.host)
        for x in ('closed.compareAndSet','executor.shutdownNow()','main.removeCallbacksAndMessages(null)','cache.evictAll()'):
            self.assertIn(x,self.picker)
    def test_mirror_and_history(self):
        for f in L.glob('*.kt'):
            self.assertEqual(f.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/f.name).read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release437,\n  _release436,'),2)
