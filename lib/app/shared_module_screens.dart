import 'package:flutter/material.dart';

import '../screens/appearance_settings_screen.dart';
import '../screens/storage_backup_screen.dart';
import '../screens/error_center_screen.dart';
import '../screens/system_health_screen.dart';
import '../screens/multi_camera_screen.dart';
import '../screens/github_updates_screen.dart';
import '../modules/meu_celular/meu_celular_screen.dart';

/// Shared destinations: the same screens and services from HOME and app navigation.
/// No activity, engine, timer or service is started by this registry.
enum SharedModule { appearance, backup, diagnostics, health, cameras, updates, device }

Widget sharedModuleScreen(SharedModule module) => switch (module) {
  SharedModule.appearance => const AppearanceSettingsScreen(),
  SharedModule.backup => const StorageBackupScreen(),
  SharedModule.diagnostics => const ErrorCenterScreen(),
  SharedModule.health => const SystemHealthScreen(),
  SharedModule.cameras => const MultiCameraScreen(),
  SharedModule.updates => const GitHubUpdatesScreen(),
  SharedModule.device => const MeuCelularScreen(),
};

SharedModule? sharedModuleIdForScreen(Widget screen) => switch (screen) {
  AppearanceSettingsScreen() => SharedModule.appearance,
  StorageBackupScreen() => SharedModule.backup,
  ErrorCenterScreen() => SharedModule.diagnostics,
  SystemHealthScreen() => SharedModule.health,
  MultiCameraScreen() => SharedModule.cameras,
  GitHubUpdatesScreen() => SharedModule.updates,
  MeuCelularScreen() => SharedModule.device,
  _ => null,
};
