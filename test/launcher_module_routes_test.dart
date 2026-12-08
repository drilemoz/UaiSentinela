import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/screens/clock_dashboard_screen.dart';
import 'package:uaisentinela/app/launcher_module_routes.dart';
import 'package:uaisentinela/app/shared_module_screens.dart';
import 'package:uaisentinela/screens/appearance_settings_screen.dart';
import 'package:uaisentinela/screens/storage_backup_screen.dart';
import 'package:uaisentinela/screens/error_center_screen.dart';
import 'package:uaisentinela/screens/github_updates_screen.dart';
import 'package:uaisentinela/modules/meu_celular/meu_celular_screen.dart';
import 'package:uaisentinela/screens/events_screen.dart';
import 'package:uaisentinela/screens/remote_gallery_screen.dart';
import 'package:uaisentinela/screens/statistics_screen.dart';
import 'package:uaisentinela/screens/monitor_connect_screen.dart';
import 'package:uaisentinela/screens/map_workspace_shell.dart';
import 'package:uaisentinela/screens/multi_camera_screen.dart';
import 'package:uaisentinela/screens/settings_screen.dart';
import 'package:uaisentinela/screens/system_health_screen.dart';
import 'package:uaisentinela/screens/trip_planning_screen.dart';

void main() {
  test('abre somente os quinze módulos Flutter conhecidos', () {
    expect(launcherModuleScreen('clock'), isA<ClockDashboardScreen>());
    expect(launcherModuleScreen('monitor'), isA<MonitorConnectScreen>());
    expect(launcherModuleScreen('maps'), isA<MapWorkspaceShell>());
    expect(launcherModuleScreen('trips'), isA<TripPlanningScreen>());
    expect(launcherModuleScreen('cameras'), isA<MultiCameraScreen>());
    expect(launcherModuleScreen('history'), isA<EventsScreen>());
    expect(launcherModuleScreen('statistics'), isA<StatisticsScreen>());
    final gallery = launcherModuleScreen('gallery') as RemoteGalleryScreen;
    expect(gallery.autoConnect, isFalse);
    expect(const RemoteGalleryScreen().autoConnect, isTrue);
    expect(launcherModuleScreen('device'), isA<MeuCelularScreen>());
    expect(launcherModuleScreen('settings'), isA<SettingsScreen>());
    expect(launcherModuleScreen('health'), isA<SystemHealthScreen>());
    expect(launcherModuleScreen('appearance'), isA<AppearanceSettingsScreen>());
    expect(launcherModuleScreen('backup'), isA<StorageBackupScreen>());
    expect(launcherModuleScreen('diagnostics'), isA<ErrorCenterScreen>());
    expect(launcherModuleScreen('updates'), isA<GitHubUpdatesScreen>());
  });

  test('HOME e navegação interna usam a mesma fábrica de telas', () {
    for (final module in SharedModule.values) {
      expect(launcherModuleScreen(module.name).runtimeType,
          sharedModuleScreen(module).runtimeType);
    }
  });

  test('identificadores desconhecidos e rotas arbitrárias são recusados', () {
    for (final id in <String?>[null, '', '/settings', 'MAPS', 'transmission', 'launcherbackup', 'energy', 'al_systems', 'unknown']) {
      expect(launcherModuleScreen(id), isNull);
    }
  });
}
