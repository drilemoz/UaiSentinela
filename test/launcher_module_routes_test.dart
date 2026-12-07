import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/app/launcher_module_routes.dart';
import 'package:uaisentinela/modules/meu_celular/meu_celular_screen.dart';
import 'package:uaisentinela/screens/events_screen.dart';
import 'package:uaisentinela/screens/map_workspace_shell.dart';
import 'package:uaisentinela/screens/multi_camera_screen.dart';
import 'package:uaisentinela/screens/settings_screen.dart';
import 'package:uaisentinela/screens/system_health_screen.dart';
import 'package:uaisentinela/screens/trip_planning_screen.dart';

void main() {
  test('abre somente os sete módulos conhecidos', () {
    expect(launcherModuleScreen('maps'), isA<MapWorkspaceShell>());
    expect(launcherModuleScreen('trips'), isA<TripPlanningScreen>());
    expect(launcherModuleScreen('cameras'), isA<MultiCameraScreen>());
    expect(launcherModuleScreen('history'), isA<EventsScreen>());
    expect(launcherModuleScreen('device'), isA<MeuCelularScreen>());
    expect(launcherModuleScreen('settings'), isA<SettingsScreen>());
    expect(launcherModuleScreen('health'), isA<SystemHealthScreen>());
  });

  test('identificadores desconhecidos e rotas arbitrárias são recusados', () {
    for (final id in <String?>[null, '', '/settings', 'MAPS', 'transmission', 'updates']) {
      expect(launcherModuleScreen(id), isNull);
    }
  });
}
