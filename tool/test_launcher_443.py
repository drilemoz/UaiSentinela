"""Shared appearance: contract checks, not an Android runtime test."""
from pathlib import Path
import unittest
import re
ROOT=Path(__file__).resolve().parents[1]
NATIVE=ROOT/'tool/android/launcher_home'
class SharedAppearance443(unittest.TestCase):
    def test_single_writer_and_atomic_replace(self):
        service=(ROOT/'lib/services/appearance_settings_service.dart').read_text()
        self.assertIn('appearance_settings.json',service)
        self.assertIn('_writeQueue.then',service)
        self.assertIn('await temp.rename(file.path)',service)
        self.assertNotIn('await file.delete()',service)
        native=(NATIVE/'LauncherDesign.kt').read_text()
        self.assertIn('appearance_settings.json',native)
        self.assertIn('settings?.optString("accent")',native)
        self.assertNotIn('appearance.theme',native)
    def test_shared_palette(self):
        dart=(ROOT/'lib/core/uaisentinela_design.dart').read_text()
        kotlin=(NATIVE/'SharedAppearancePolicy.kt').read_text()
        for token in ('FF16B8FF','FF006FA8','FFD0BCFF','FF6545B0','FFFFB84D','FF965000','FF53DCC8','FF006B60'):
            self.assertIn(token,dart)
            self.assertIn(token,kotlin)
        self.assertIn('onPrimary: dark',dart)
    def test_menu_and_local_layout(self):
        activity=(NATIVE/'LauncherActivity.kt').read_text()
        dialog=(NATIVE/'LauncherAppearanceDialog.kt').read_text()
        self.assertIn('20 -> openModule(LauncherModule.APPEARANCE)',activity)
        self.assertIn('"Aparência" to listOf(20, 0, 15)',activity)
        self.assertNotIn('Tema do launcher',dialog)
        self.assertIn('onSave(LauncherAppearance(current.theme,',dialog)
        self.assertIn('next != design || nextAppearance != appearance',activity)
    def test_legacy_backup_compatible(self):
        self.assertIn('"theme"', (NATIVE/'LauncherBackupPolicy.kt').read_text())
        self.assertIn('legacy backup field', (NATIVE/'LauncherAppearance.kt').read_text())
        self.assertNotIn('appearance_settings.json',(NATIVE/'LauncherBackup.kt').read_text())
