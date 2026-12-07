import 'dart:convert';

import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/services/appearance_settings_service.dart';
import 'package:uaisentinela/services/backup_export_service.dart';

void main() {
  const backup = BackupExportService();
  Uint8List encode(Object value) => Uint8List.fromList(utf8.encode(jsonEncode(value)));
  test('rejeita formatos desconhecidos e conteúdo sem seções', () async {
    for (final raw in <Object>[
      [],
      {'schema': 9},
      {'schema': 1},
      {'schema': 2, 'format': 'uaisentinela-settings'},
      {'schema': 1, 'format': 'outro', 'profile': {}},
    ]) {
      await expectLater(backup.restoreSettingsBytes(encode(raw)), throwsFormatException);
    }
  });
  test('rejeita arquivos vazios, UTF-8 inválido e excesso de tamanho', () async {
    for (final raw in [Uint8List(0), Uint8List.fromList([255]), Uint8List(BackupExportService.maxBytes + 1)]) {
      await expectLater(backup.restoreSettingsBytes(raw), throwsFormatException);
    }
  });
  test('valida tema e cor sem gravar arquivos', () {
    for (final theme in AppThemePreference.values) {
      for (final accent in AppAccentColor.values) {
        expect(() => AppearanceSettingsService.validatePortableAppearance({'version': 1, 'theme': theme.name, 'accent': accent.name}), returnsNormally);
      }
    }
    expect(() => AppearanceSettingsService.validatePortableAppearance({'version': 1, 'theme': 'other', 'accent': 'blue'}), throwsFormatException);
    expect(() => AppearanceSettingsService.validatePortableAppearance({'version': 2, 'theme': 'dark', 'accent': 'blue'}), throwsFormatException);
  });
}
