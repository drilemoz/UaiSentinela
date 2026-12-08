import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/app/launcher_module_navigation.dart';
import 'package:uaisentinela/app/launcher_module_routes.dart';

void main() {
  test('canonical names match all Flutter modules', () {
    for (final id in ['maps', 'trips', 'cameras', 'history', 'device',
      'settings', 'health', 'appearance', 'backup', 'diagnostics', 'updates', 'monitor', 'clock', 'gallery', 'statistics']) {
      final screen = launcherModuleScreen(id)!;
      expect(launcherModuleIdForScreen(screen), id);
      expect(sharedScreenRoute(screen).settings.name, launcherModuleRouteName(id));
    }
    expect(launcherModuleIdForScreen(const SizedBox()), isNull);
  });

  testWidgets('observer follows covered, popped, removed and replaced routes', (tester) async {
    final observer = LauncherModuleNavigation();
    final key = GlobalKey<NavigatorState>();
    await tester.pumpWidget(MaterialApp(
      navigatorKey: key,
      navigatorObservers: [observer],
      home: const Scaffold(body: Text('Home')),
    ));
    final nav = key.currentState!;
    Route<void> page(String id) => MaterialPageRoute<void>(
      settings: RouteSettings(name: launcherModuleRouteName(id)),
      builder: (_) => Scaffold(body: Text(id)),
    );
    final mapsName = launcherModuleRouteName('maps');
    final tripsName = launcherModuleRouteName('trips');
    expect(observer.presence(mapsName), ModuleRoutePresence.absent);
    final maps = page('maps');
    nav.push(maps);
    await tester.pumpAndSettle();
    expect(observer.presence(mapsName), ModuleRoutePresence.current);
    nav.push(page('trips'));
    await tester.pumpAndSettle();
    expect(observer.presence(mapsName), ModuleRoutePresence.covered);
    expect(observer.presence(tripsName), ModuleRoutePresence.current);
    nav.pop();
    await tester.pumpAndSettle();
    expect(observer.presence(tripsName), ModuleRoutePresence.absent);
    expect(observer.presence(mapsName), ModuleRoutePresence.current);
    nav.pushReplacement(page('device'));
    await tester.pumpAndSettle();
    expect(observer.presence(mapsName), ModuleRoutePresence.absent);
    final trips = page('trips');
    nav.push(trips);
    await tester.pumpAndSettle();
    nav.push(page('history'));
    await tester.pumpAndSettle();
    nav.removeRoute(trips);
    await tester.pumpAndSettle();
    expect(observer.presence(tripsName), ModuleRoutePresence.absent);
  });
}
