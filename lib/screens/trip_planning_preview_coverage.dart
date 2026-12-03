part of 'trip_planning_screen.dart';

extension _TripPreviewCoverage on _TripPlanningScreenState {
  String _previewCoverageMessage(MapCyclingRoute route) {
    if (route.points.length < 2) {
      return 'Traçado insuficiente para verificar a cobertura do mapa.';
    }
    final package = _selectedPreviewMap;
    if (package == null) return 'Nenhum MBTiles disponível. Importe um na aba Mapas.';
    if (_previewOfflineTileProvider == null) {
      return 'Não foi possível abrir este MBTiles. Verifique o arquivo na aba Mapas.';
    }
    if (!package.hasBounds) {
      return 'MBTiles aberto sem limites geográficos informados. Cobertura não verificada.';
    }
    final points = route.points;
    final step = (points.length / 80).ceil().clamp(1, 100000).toInt();
    var matches = 0;
    var count = 0;
    for (var i = 0; i < points.length; i += step) {
      count++;
      if (package.contains(
        latitude: points[i].latitude,
        longitude: points[i].longitude,
      )) {
        matches++;
      }
    }
    if (matches < count) {
      return 'Atenção: $matches de $count amostras da rota estão dentro '
          'dos limites do MBTiles; trechos podem ficar sem mapa.';
    }
    return 'Rota dentro dos limites declarados do MBTiles. A presença '
        'de todos os tiles e níveis de zoom não foi verificada.';
  }

  List<RouteExplorerResult> _offlinePoisOnRoute(MapCyclingRoute route) {
    final packages = _savedPois.offlinePackages;
    if (packages.isEmpty || route.points.length < 2) {
      return const <RouteExplorerResult>[];
    }
    final signature = packages.map((p) =>
        '${p.id}:${p.itemCount}:${p.updatedAt.millisecondsSinceEpoch}').join('|');
    if (identical(_cachedPoiRoute, route) &&
        _cachedPoiPackageSignature == signature) {
      return _cachedPoiMarkers;
    }
    final source = <String, RouteExplorerResult>{};
    final candidates = <MapDestinationSearchResult>[];
    var south = double.infinity;
    var north = double.negativeInfinity;
    var west = double.infinity;
    var east = double.negativeInfinity;
    for (final point in route.points) {
      if (point.latitude < south) south = point.latitude;
      if (point.latitude > north) north = point.latitude;
      if (point.longitude < west) west = point.longitude;
      if (point.longitude > east) east = point.longitude;
    }
    for (final package in packages) {
      for (final poi in package.items) {
        // Caixa grosseira antes da projeção precisa evita varrer arquivos
        // enormes a cada desenho da tela; não substitui o teste geodésico.
        if (poi.latitude < south - 0.04 || poi.latitude > north + 0.04 ||
            poi.longitude < west - 0.04 || poi.longitude > east + 0.04) {
          continue;
        }
        final key = '${poi.category.name}:${poi.latitude.toStringAsFixed(5)}:'
            '${poi.longitude.toStringAsFixed(5)}';
        if (source.containsKey(key)) continue;
        source[key] = poi;
        candidates.add(MapDestinationSearchResult(
          id: key,
          title: poi.title,
          subtitle: poi.subtitle,
          latitude: poi.latitude,
          longitude: poi.longitude,
          distanceMeters: 0,
          kind: MapDestinationKind.pointOfInterest,
          source: 'offline',
          poiCategory: poi.category,
        ));
        // Evita varrer milhões de elementos em pacotes enormes na UI.
        if (candidates.length >= 650) break;
      }
      if (candidates.length >= 650) break;
    }
    final located = RouteCorridorIndex.locate(
      route: route.points,
      routeDistanceMeters: route.distanceMeters,
      places: candidates,
      maximumProximityMeters: 2500,
      maximumResults: 40,
    );
    final markers = <RouteExplorerResult>[
      for (final match in located)
        if (source[match.place.id] != null) source[match.place.id]!,
    ];
    _cachedPoiRoute = route;
    _cachedPoiPackageSignature = signature;
    _cachedPoiMarkers = markers;
    return markers;
  }

  List<RouteCorridorPlace> _nearbyRoutePlaces(PlannedBikeTrip trip) {
    if (identical(_cachedTripForPlaces, trip)) return _cachedTripMatches;
    final located = RouteCorridorIndex.locate(
      route: trip.selectedRoute.points,
      routeDistanceMeters: trip.selectedRoute.distanceMeters,
      places: trip.places,
      maximumProximityMeters: 3500,
      maximumResults: 100,
    );
    _cachedTripForPlaces = trip;
    _cachedTripMatches = located;
    return located;
  }
}
