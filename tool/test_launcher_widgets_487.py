"""Static wiring checks; Android host rendering requires instrumentation."""
from pathlib import Path
import unittest
L=Path(__file__).resolve().parent/'android/launcher_home'
class Widgets487(unittest.TestCase):
    def setUp(self): self.s=(L/'LauncherExternalWidget.kt').read_text()
    def test_migration_and_journal(self):
        self.s += (L/'LauncherExternalWidgetJournal.kt').read_text()
        for x in ('Policy.migrate(decode(json))','json.getJSONArray("widgets")','put("schema", 4)','require(json.getInt("schema") in 2..4)','require(journalReadable && next.valid())','if (journalReadable) owned()?.let','journalReadable = false'):
            self.assertIn(x,self.s)
    def test_independent_mutations(self):
        for x in ('state.canAdd()', 'state.copy(transaction = Policy.State(pending = id','save(state.complete())','save(state.resize(id,','save(state.move(id, -1))','save(state.move(id, 1))','save(state.remove(id))','save(state.copy(transaction = Policy.State()))'):
            self.assertIn(x,self.s)
        self.assertNotIn('host.deleteHost()',self.s)
    def test_views_and_lifecycle(self):
        for x in ('state.widgets.forEach { record','shown[id] = widget','shown[id] !== widget','applyPageVisibility()','rendered == state.widgets','state.widgets.isEmpty() && state.transaction.pending <= 0'):
            self.assertIn(x,self.s)
