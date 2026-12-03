part of 'map_monitoring_screen.dart';

extension _MapPoiPresentation on _MapMonitoringScreenState {
  bool _matchesPoiFilter(
    RouteExplorerResult item,
    _MapPoiQuickFilter filter,
  ) {
    return switch (filter) {
      _MapPoiQuickFilter.all => true,
      _MapPoiQuickFilter.fuel => item.category == RouteExplorerCategory.fuel,
      _MapPoiQuickFilter.food =>
        item.category == RouteExplorerCategory.restaurant,
      _MapPoiQuickFilter.health =>
        item.category == RouteExplorerCategory.health,
      _MapPoiQuickFilter.water => item.category == RouteExplorerCategory.water,
      _MapPoiQuickFilter.nature =>
        item.category == RouteExplorerCategory.viewpoint ||
            item.category == RouteExplorerCategory.waterfall ||
            item.category == RouteExplorerCategory.riverBridge,
      _MapPoiQuickFilter.travel =>
        item.category == RouteExplorerCategory.camping ||
            item.category == RouteExplorerCategory.workshop ||
            item.category == RouteExplorerCategory.market,
      _MapPoiQuickFilter.other => item.category == RouteExplorerCategory.stop,
    };
  }

  String _poiFilterLabel(_MapPoiQuickFilter filter) => switch (filter) {
        _MapPoiQuickFilter.all => 'Todos',
        _MapPoiQuickFilter.fuel => 'Postos',
        _MapPoiQuickFilter.food => 'Comida',
        _MapPoiQuickFilter.health => 'Saúde',
        _MapPoiQuickFilter.water => 'Água',
        _MapPoiQuickFilter.nature => 'Natureza',
        _MapPoiQuickFilter.travel => 'Bike/viagem',
        _MapPoiQuickFilter.other => 'Outros',
      };

  IconData _poiIcon(RouteExplorerCategory category) => switch (category) {
        RouteExplorerCategory.fuel => Icons.local_gas_station_rounded,
        RouteExplorerCategory.restaurant => Icons.restaurant_rounded,
        RouteExplorerCategory.stop => Icons.local_parking_rounded,
        RouteExplorerCategory.workshop => Icons.build_rounded,
        RouteExplorerCategory.health => Icons.local_hospital_rounded,
        RouteExplorerCategory.water => Icons.water_drop_rounded,
        RouteExplorerCategory.camping => Icons.home_rounded,
        RouteExplorerCategory.viewpoint => Icons.visibility_rounded,
        RouteExplorerCategory.waterfall => Icons.water_drop_rounded,
        RouteExplorerCategory.market => Icons.shopping_cart,
        RouteExplorerCategory.riverBridge => Icons.water_rounded,
      };

  Color _poiColor(RouteExplorerCategory category) => switch (category) {
        RouteExplorerCategory.fuel => Colors.orange.shade700,
        RouteExplorerCategory.restaurant => Colors.deepOrange.shade600,
        RouteExplorerCategory.stop => Colors.indigo.shade600,
        RouteExplorerCategory.workshop => Colors.amber.shade800,
        RouteExplorerCategory.health => Colors.red.shade600,
        RouteExplorerCategory.water => Colors.blue.shade600,
        RouteExplorerCategory.camping => Colors.green.shade700,
        RouteExplorerCategory.viewpoint => Colors.teal.shade700,
        RouteExplorerCategory.waterfall => Colors.lightBlue.shade700,
        RouteExplorerCategory.market => Colors.purple.shade600,
        RouteExplorerCategory.riverBridge => Colors.cyan.shade700,
      };
}
