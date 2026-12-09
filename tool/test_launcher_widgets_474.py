"""Source contracts for staged widgets, clock and dock. No Android UI execution."""
import unittest
from pathlib import Path
L=Path(__file__).resolve().parent/'android/launcher_home'
class Widgets474(unittest.TestCase):
    def test_shortcut_limit(self):
        s=(L/'LauncherWidgetSettings.kt').read_text()
        for token in ('ui.selector(form', 'ui.switch(form', 'checks.count { it.second.isChecked }', 'control.isChecked || total < LauncherWidgetPolicy.MAX_SHORTCUTS', 'LauncherWidgetPolicy.selectedOrder(order, selected)', 'LauncherWidgetPolicy.canSave(selected)'):
            self.assertIn(token,s)
        self.assertEqual(s.count('onSave(LauncherWidgetConfig'),1)
    def test_clock_actions(self):
        s=(L/'LauncherActivity.kt').read_text().split('private fun showClockActions()')[1].split('private fun renderDesktopEmpty()')[0] + (L/'LauncherClockEditors.kt').read_text()
        for token in ('ui.switch(content, "Mostrar relógio"','names.setClockVisible(checked)','setTitle("Restaurar relógio?")','names.setClockConfig(LauncherClockConfig())','ui.style(dialog)','LauncherClockPolicy.normalize'):
            self.assertIn(token,s)
    def test_dock_picker(self):
        s=(L/'LauncherActivity.kt').read_text().split('private fun chooseDockApp()')[1].split('private fun setOrganizing')[0]
        for token in ('LauncherAppNamesDialog.show','names.label(it)','app.component in appsByComponent','app.component !in dock.components()','dock.place(app.component, null)'):
            self.assertIn(token,s)
        self.assertNotIn('.setItems(',s)
    def test_external_manager(self):
        s=(L/'LauncherExternalWidget.kt').read_text().split('private fun manageActive(id: Int)')[1].split('private fun add(')[0]
        for token in ('range?.adjustable == true','ui.navigationRow','setTitle("Remover widget?")','state.record(id) != null','currentRange.adjustable','ui.style(dialog)','adapter.close()'):
            self.assertIn(token,s)
    def test_dock_section(self):
        s=(L/'LauncherAppearanceDialog.kt').read_text().split('private fun dock(')[1].split('private fun icons(')[0]
        for token in ('Visibilidade e fundo','Ícones e nomes','dock.isChecked && dockLabels.isChecked','current.copy(showDock = dock.isChecked'):
            self.assertIn(token,s)
