import 'package:flutter/material.dart';

import 'shared_module_screens.dart';

import '../screens/events_screen.dart';
import '../screens/remote_gallery_screen.dart';
import '../screens/statistics_screen.dart';
import '../screens/clock_dashboard_screen.dart';
import '../screens/monitor_connect_screen.dart';
import '../screens/map_workspace_shell.dart';
import '../screens/settings_screen.dart';
import '../screens/trip_planning_screen.dart';

/// Explicit allowlist shared with the Kotlin launcher. No arbitrary route names.
Widget? launcherModuleScreen(String? id) => switch (id) {
  'monitor' => const MonitorConnectScreen(),
  'clock' => const ClockDashboardScreen(),
  'maps' => const MapWorkspaceShell(),
  'trips' => const TripPlanningScreen(),
  'cameras' => sharedModuleScreen(SharedModule.cameras),
  'history' => const EventsScreen(),
  'gallery' => const RemoteGalleryScreen(autoConnect: false),
  'statistics' => const StatisticsScreen(),
  'device' => sharedModuleScreen(SharedModule.device),
  'settings' => const SettingsScreen(),
  'health' => sharedModuleScreen(SharedModule.health),
  'appearance' => sharedModuleScreen(SharedModule.appearance),
  'backup' => sharedModuleScreen(SharedModule.backup),
  'diagnostics' => sharedModuleScreen(SharedModule.diagnostics),
  'updates' => sharedModuleScreen(SharedModule.updates),
  _ => null,
};

/// Stable route names for the shared module screens, independent of entry point.
String launcherModuleRouteName(String id) => 'launcher-module/$id';

String? launcherModuleIdForScreen(Widget screen) => switch (screen) {
  MonitorConnectScreen() => 'monitor',
  ClockDashboardScreen() => 'clock',
  MapWorkspaceShell() => 'maps',
  TripPlanningScreen() => 'trips',
  EventsScreen() => 'history',
  RemoteGalleryScreen() => 'gallery',
  StatisticsScreen() => 'statistics',
  SettingsScreen() => 'settings',
  _ => sharedModuleIdForScreen(screen)?.name,
};

MaterialPageRoute<void> sharedScreenRoute(Widget screen) {
  final id = launcherModuleIdForScreen(screen);
  return MaterialPageRoute<void>(
    settings: RouteSettings(name: id == null ? null : launcherModuleRouteName(id)),
    builder: (_) => screen,
  );
}
