import 'dart:convert';
import 'dart:io';

import 'package:flutter/material.dart';
import 'package:path_provider/path_provider.dart';

enum AppThemePreference { system, light, dark }
enum AppAccentColor { turquoise, blue, purple, orange }

class AppearanceSettingsService extends ChangeNotifier {
  AppearanceSettingsService._();

  static final AppearanceSettingsService instance = AppearanceSettingsService._();

  AppThemePreference _themePreference = AppThemePreference.system;
  AppAccentColor _accentColor = AppAccentColor.turquoise;
  File? _file;
  bool _initialized = false;
  Future<void> _writeQueue = Future<void>.value();

  AppThemePreference get themePreference => _themePreference;
  AppAccentColor get accentColor => _accentColor;

  ThemeMode get themeMode => switch (_themePreference) {
        AppThemePreference.system => ThemeMode.system,
        AppThemePreference.light => ThemeMode.light,
        AppThemePreference.dark => ThemeMode.dark,
      };

  Color get seedColor => switch (_accentColor) {
        AppAccentColor.turquoise => const Color(0xFF20BFA9),
        AppAccentColor.blue => const Color(0xFF3B82F6),
        AppAccentColor.purple => const Color(0xFF8B5CF6),
        AppAccentColor.orange => const Color(0xFFF59E0B),
      };

  Future<void> initialize() async {
    if (_initialized) return;
    final root = await getApplicationSupportDirectory();
    _file = File('${root.path}${Platform.pathSeparator}appearance_settings.json');
    final file = _file!;
    if (await file.exists()) {
      try {
        final raw = jsonDecode(await file.readAsString());
        if (raw is Map) {
          final map = raw.cast<String, dynamic>();
          final themeName = map['theme'] as String?;
          final accentName = map['accent'] as String?;
          _themePreference = AppThemePreference.values.firstWhere(
            (value) => value.name == themeName,
            orElse: () => AppThemePreference.system,
          );
          _accentColor = AppAccentColor.values.firstWhere(
            (value) => value.name == accentName,
            orElse: () => AppAccentColor.turquoise,
          );
        }
      } catch (_) {
        _themePreference = AppThemePreference.system;
        _accentColor = AppAccentColor.turquoise;
      }
    }
    _initialized = true;
  }

  Future<void> setThemePreference(AppThemePreference value) async {
    await initialize();
    if (_themePreference == value) return;
    _themePreference = value;
    notifyListeners();
    await _persist();
  }

  Future<void> setAccentColor(AppAccentColor value) async {
    await initialize();
    if (_accentColor == value) return;
    _accentColor = value;
    notifyListeners();
    await _persist();
  }

  Future<Map<String, Object?>> exportPortableAppearance() async {
    await initialize();
    return <String, Object?>{
      'version': 1,
      'theme': _themePreference.name,
      'accent': _accentColor.name,
    };
  }

  static void validatePortableAppearance(Map<String, dynamic> raw) {
    if (raw['version'] != 1 ||
        !AppThemePreference.values.any((value) => value.name == raw['theme']) ||
        !AppAccentColor.values.any((value) => value.name == raw['accent'])) {
      throw const FormatException('Aparência incompatível.');
    }
  }

  Future<void> importPortableAppearance(Map<String, dynamic> raw) async {
    validatePortableAppearance(raw);
    await initialize();
    final oldTheme = _themePreference;
    final oldAccent = _accentColor;
    _themePreference = AppThemePreference.values.byName(raw['theme'] as String);
    _accentColor = AppAccentColor.values.byName(raw['accent'] as String);
    try {
      await _persist();
    } catch (_) {
      _themePreference = oldTheme;
      _accentColor = oldAccent;
      rethrow;
    }
    notifyListeners();
  }

  Future<void> _persist() {
    final snapshot = jsonEncode(<String, Object?>{
      'version': 1,
      'theme': _themePreference.name,
      'accent': _accentColor.name,
    });
    final file = _file!;
    // Serialize writes and replace the file atomically on Android. The HOME
    // never reads an intermediate empty file or writes this shared preference.
    final pending = _writeQueue.then((_) async {
      final temp = File('${file.path}.tmp');
      await temp.writeAsString(snapshot, flush: true);
      await temp.rename(file.path);
    });
    _writeQueue = pending.then<void>((_) {}, onError: (Object _, StackTrace __) {});
    return pending;
  }
}
