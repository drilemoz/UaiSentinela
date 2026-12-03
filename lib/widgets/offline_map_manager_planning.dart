part of 'offline_map_manager_sheet.dart';

extension _OfflineMapPlanningMath on _OfflineMapManagerSheetState {
  LatLngBounds _boundsAround(LatLng center, double radiusKm) {
    final latDelta = radiusKm / 111.0;
    final cosLat = math
        .cos(center.latitude * math.pi / 180)
        .abs()
        .clamp(0.15, 1.0)
        .toDouble();
    final lonDelta = radiusKm / (111.0 * cosLat);
    return LatLngBounds(
      LatLng(center.latitude - latDelta, center.longitude - lonDelta),
      LatLng(center.latitude + latDelta, center.longitude + lonDelta),
    );
  }

  LatLngBounds _routeBounds(List<LatLng> route, {required double marginKm}) {
    var minLat = route.first.latitude;
    var maxLat = route.first.latitude;
    var minLon = route.first.longitude;
    var maxLon = route.first.longitude;
    for (final point in route.skip(1)) {
      minLat = math.min(minLat, point.latitude);
      maxLat = math.max(maxLat, point.latitude);
      minLon = math.min(minLon, point.longitude);
      maxLon = math.max(maxLon, point.longitude);
    }
    final center = LatLng((minLat + maxLat) / 2, (minLon + maxLon) / 2);
    final margin = _boundsAround(center, marginKm);
    final latMargin = (margin.north - margin.south) / 2;
    final lonMargin = (margin.east - margin.west) / 2;
    return LatLngBounds(
      LatLng(minLat - latMargin, minLon - lonMargin),
      LatLng(maxLat + latMargin, maxLon + lonMargin),
    );
  }

  int _maxZoomForBounds(LatLngBounds bounds, int safeBytes) {
    if (safeBytes <= 0) return 13;
    for (var zoom = 17; zoom >= 13; zoom--) {
      final estimate = _service.estimateBounds(
        bounds: _toOfflineBounds(bounds),
        minZoom: 8,
        maxZoom: zoom,
      );
      if (estimate.bytes <= safeBytes) return zoom;
    }
    return 13;
  }

  double _maxRadiusForZoom(
    LatLng center,
    int zoom,
    int safeBytes,
  ) {
    const minRadius = 1.0;
    const maxRadius = 50.0;
    if (safeBytes <= 0) return minRadius;

    bool fits(double radius) => _service
        .estimateBounds(
          bounds: _toOfflineBounds(_boundsAround(center, radius)),
          minZoom: 8,
          maxZoom: zoom,
        )
        .bytes <=
        safeBytes;

    if (!fits(minRadius)) return minRadius;
    if (fits(maxRadius)) return maxRadius;

    var low = minRadius;
    var high = maxRadius;
    for (var i = 0; i < 14; i++) {
      final middle = (low + high) / 2;
      if (fits(middle)) {
        low = middle;
      } else {
        high = middle;
      }
    }
    return math.max(minRadius, (low * 10).floor() / 10);
  }

  double _maxRouteBufferForZoom(
    List<LatLng> route,
    int zoom,
    int safeBytes,
  ) {
    const minBuffer = 0.5;
    const maxBuffer = 5.0;
    if (safeBytes <= 0 || route.length < 2) return minBuffer;

    bool fits(double buffer) => _service
        .estimateRoute(
          route: route,
          bufferKm: buffer,
          minZoom: 8,
          maxZoom: zoom,
        )
        .bytes <=
        safeBytes;

    if (!fits(minBuffer)) return minBuffer;
    if (fits(maxBuffer)) return maxBuffer;

    var low = minBuffer;
    var high = maxBuffer;
    for (var i = 0; i < 12; i++) {
      final middle = (low + high) / 2;
      if (fits(middle)) {
        low = middle;
      } else {
        high = middle;
      }
    }
    return math.max(minBuffer, (low * 10).floor() / 10);
  }

  String _qualityLabel(int zoom) => switch (zoom) {
        <= 13 => 'Básico',
        14 => 'Equilibrado',
        15 => 'Detalhado',
        16 => 'Alto',
        _ => 'Máximo',
      };

  OfflineMapBounds _toOfflineBounds(LatLngBounds bounds) => OfflineMapBounds(
        west: bounds.west,
        south: bounds.south,
        east: bounds.east,
        north: bounds.north,
      );

  String _compactNumber(int value) {
    if (value < 1000) return '$value';
    if (value < 1000000) return '${(value / 1000).toStringAsFixed(1)} mil';
    return '${(value / 1000000).toStringAsFixed(1)} mi';
  }

  String _size(int bytes) {
    if (bytes < 1024) return '$bytes B';
    final kb = bytes / 1024;
    if (kb < 1024) return '${kb.toStringAsFixed(1)} KB';
    final mb = kb / 1024;
    if (mb < 1024) return '${mb.toStringAsFixed(1)} MB';
    return '${(mb / 1024).toStringAsFixed(2)} GB';
  }

  String _modeLabel(OfflineMapMode mode) => switch (mode) {
        OfflineMapMode.automatic => 'Auto',
        OfflineMapMode.online => 'Online',
        OfflineMapMode.offline => 'Offline',
      };
}
