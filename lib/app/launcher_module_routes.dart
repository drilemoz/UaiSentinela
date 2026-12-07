import 'package:flutter/material.dart';

import '../modules/meu_celular/meu_celular_screen.dart';
import '../screens/events_screen.dart';
import '../screens/map_workspace_shell.dart';
import '../screens/multi_camera_screen.dart';
import '../screens/settings_screen.dart';
import '../screens/system_health_screen.dart';
import '../screens/trip_planning_screen.dart';

/// Explicit allowlist shared with the Kotlin launcher. No arbitrary route names.
Widget? launcherModuleScreen(String? id) => switch (id) {
  'maps' => const MapWorkspaceShell(),
  'trips' => const TripPlanningScreen(),
  'cameras' => const MultiCameraScreen(),
  'history' => const EventsScreen(),
  'device' => const MeuCelularScreen(),
  'settings' => const SettingsScreen(),
  'health' => const SystemHealthScreen(),
  _ => null,
};
