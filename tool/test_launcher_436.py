import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class Launcher436(unittest.TestCase):
    def setUp(self): self.s=(L/'LauncherActivity.kt').read_text()
    def test_independent_surface(self):
        for token in ('val appSurface = LauncherClockSurface(this)', 'appSurface.addView(desktopClock', 'appSurface.apps = grid', 'appSurface.clock = desktopClock', 'renderDesktopClock()'):
            self.assertIn(token,self.s)
        self.assertNotIn('workspace.addView(desktopClock',self.s)
    def test_drag_and_cancel(self):
        for token in ('desktopClock.startDragAndDrop','event.localState !== token','saveClockPlacement(clockSurface.drop(event.x, event.y))','clockDrag != null -> cancelClockDrag()','desktopClock.cancelDragAndDrop()'):
            self.assertIn(token,self.s)
    def test_edit_and_removal(self):
        for token in ('Mostrar relógio','Posição e tamanho','Restaurar posição e tamanho','setPositiveButton("Salvar")','names.setClockVisible(checked)','setAutoSizeTextTypeUniformWithConfiguration(12, config.size'):
            self.assertIn(token,self.s + (L/'LauncherClockRenderer.kt').read_text())
    def test_persistence_backup(self):
        names=(L/'LauncherNames.kt').read_text(); backup=(L/'LauncherBackupPolicy.kt').read_text()
        for key in ('clock_x','clock_y','clock_size','clock_visible'):
            self.assertIn(key,names); self.assertIn(key,backup)
        self.assertIn('LauncherClockPolicy.normalize',names)
    def test_stable_grid_contract(self):
        surf=(L/'LauncherClockSurface.kt').read_text(); policy=(L/'LauncherClockPolicy.kt').read_text()
        for marker in ('apps.measure(exact(g.width), exact(g.height))','clock.layout(c.left, c.top','apps.layout(g.left, g.top','else LauncherClockPolicy.Layout'):
            self.assertIn(marker,surf)
        self.assertIn('val grid = Bounds(0, 0, w, h)',policy)
        self.assertIn('LauncherClockPlacement.available',self.s)
    def test_mirror(self):
        for p in L.glob('*.kt'): self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
