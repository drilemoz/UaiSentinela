import 'package:flutter/material.dart';

import 'shared_module_screens.dart';

import '../screens/events_screen.dart';
import '../screens/monitor_connect_screen.dart';
import '../screens/map_workspace_shell.dart';
import '../screens/settings_screen.dart';
import '../screens/trip_planning_screen.dart';

/// Explicit allowlist shared with the Kotlin launcher. No arbitrary route names.
Widget? launcherModuleScreen(String? id) => switch (id) {
  'monitor' => const MonitorConnectScreen(),
  'maps' => const MapWorkspaceShell(),
  'trips' => const TripPlanningScreen(),
  'cameras' => sharedModuleScreen(SharedModule.cameras),
  'history' => const EventsScreen(),
  'device' => sharedModuleScreen(SharedModule.device),
  'settings' => const SettingsScreen(),
  'health' => sharedModuleScreen(SharedModule.health),
  'appearance' => sharedModuleScreen(SharedModule.appearance),
  'backup' => sharedModuleScreen(SharedModule.backup),
  'diagnostics' => sharedModuleScreen(SharedModule.diagnostics),
  'updates' => sharedModuleScreen(SharedModule.updates),
  _ => null,
};
