import 'package:flutter/material.dart';

/// Tracks mounted routes without owning their state or keeping removed routes alive.
/// Never pop a route on behalf of a launcher shortcut: editors and dialogs may
/// contain unsaved data, and some screens return typed results to their caller.
enum ModuleRoutePresence { absent, current, covered }

class LauncherModuleNavigation extends NavigatorObserver {
  final List<Route<dynamic>> _routes = [];

  ModuleRoutePresence presence(String name) {
    if (_routes.isNotEmpty && _routes.last.settings.name == name &&
        _routes.last.isCurrent) {
      return ModuleRoutePresence.current;
    }
    return _routes.any((route) => route.isActive && route.settings.name == name)
        ? ModuleRoutePresence.covered
        : ModuleRoutePresence.absent;
  }

  @override
  void didPush(Route<dynamic> route, Route<dynamic>? previousRoute) {
    _routes.remove(route);
    _routes.add(route);
  }

  @override
  void didPop(Route<dynamic> route, Route<dynamic>? previousRoute) {
    _routes.remove(route);
  }

  @override
  void didRemove(Route<dynamic> route, Route<dynamic>? previousRoute) {
    _routes.remove(route);
  }

  @override
  void didReplace({Route<dynamic>? newRoute, Route<dynamic>? oldRoute}) {
    final index = oldRoute == null ? -1 : _routes.indexOf(oldRoute);
    if (index >= 0) {
      if (newRoute == null) {
        _routes.removeAt(index);
      } else {
        _routes[index] = newRoute;
      }
    } else if (newRoute != null) {
      _routes.add(newRoute);
    }
  }
}
