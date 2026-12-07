from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
T=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Refinement469(unittest.TestCase):
    def test_visual_controls(self):
        c=(T/'LauncherSyncCenter.kt').read_text()
        for token in ('addView(row(checkServer, diagnose))','addView(row(configurePeriodic, stopPeriodic))','contentDescription = "Ajuda: $title"','fun AlertDialog.Builder.showStyled()','design.shape(ui, design.surface, 20, false)','Último envio confirmado','Próxima tentativa prevista','intervalButtons.chunked(3)'):
            self.assertIn(token,c)
    def test_app_selection_local(self):
        c=(T/'LauncherSyncCenter.kt').read_text()
        for token in ('getActivityIcon(app.component)','text = app.label','Buscar aplicativo','action("Usuário")','action("Sistema")','picks.fill(false)','picks.count { it } >= LauncherSyncClient.MAX_SELECTED_APPS','packages.filterIndexed { i, _ -> picks[i] }','confirmReport(sample)'):
            self.assertIn(token,c)
        self.assertNotIn('getInstalledPackages',c)
        self.assertNotIn('getInstalledApplications',c)
    def test_short_intervals_legacy(self):
        p=(T/'LauncherSyncPolicy.kt').read_text(); c=(T/'LauncherSyncClient.kt').read_text(); ui=(T/'LauncherSyncCenter.kt').read_text()
        self.assertIn('val legacyIntervals = listOf(15, 30, 60, 120, 240, 480, 1440)',p)
        self.assertIn('val intervals = listOf(5, 10) + legacyIntervals',p)
        self.assertIn('result.optJSONArray("reportIntervals")',c)
        self.assertIn('if (announced == null) LauncherSyncPolicy.legacyIntervals',c)
        self.assertIn('val intervals = supportedIntervals.get()',ui)
    def test_immediate_requires_authorization(self):
        c=(T/'LauncherSyncCenter.kt').read_text(); p=(T/'LauncherPeriodicSync.kt').read_text()
        self.assertLess(c.index('setTitle("Autorizar sincronização periódica?")'),c.index('periodic.configure(link'))
        self.assertIn('nextAt = SystemClock.elapsedRealtime()',p)
        self.assertIn('fun syncNow() { if (canSyncNow()) attempt() }',p)
        self.assertIn('fun canSyncNow() = active && !reviewRequired && options() != null',p)
        self.assertNotIn('previewLocation',p);self.assertNotIn('previewApplications',p)
    def test_mirror(self):
        for n in ('LauncherSyncCenter.kt','LauncherSyncPolicy.kt','LauncherSyncClient.kt','LauncherPeriodicSync.kt'):
            self.assertEqual((T/n).read_bytes(),(A/n).read_bytes())
