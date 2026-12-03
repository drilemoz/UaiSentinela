part of 'map_monitoring_screen.dart';

extension _MapGoogleRendering on _MapMonitoringScreenState {
  Set<gmaps.Marker> _googleMarkers(
    List<MapPoiCluster> poiClusters,
    MapDestinationSearchResult? selectedMapLocation,
    MapNavigationTarget? navigationTarget,
    MapRoutePoint? current,
  ) {
    final markers = <gmaps.Marker>{};
    for (final cluster in poiClusters) {
      final item = cluster.isCluster ? null : cluster.first;
      markers.add(gmaps.Marker(
        markerId: gmaps.MarkerId(
          'poi-${item?.id ?? 'cluster-${cluster.latitude}-${cluster.longitude}'}',
        ),
        position: gmaps.LatLng(cluster.latitude, cluster.longitude),
        icon: gmaps.BitmapDescriptor.defaultMarkerWithHue(
          cluster.isCluster
              ? gmaps.BitmapDescriptor.hueAzure
              : gmaps.BitmapDescriptor.hueOrange,
        ),
        infoWindow: gmaps.InfoWindow(
          title: cluster.isCluster ? '${cluster.count} pontos próximos' : item!.title,
          snippet: cluster.isCluster
              ? 'Toque para aproximar'
              : _routeExplorer.formatDistance(item!.distanceMeters),
        ),
        onTap: () => _focusPoiCluster(cluster),
      ));
    }
    if (selectedMapLocation != null &&
        navigationTarget?.sourceId != selectedMapLocation.id) {
      markers.add(gmaps.Marker(
        markerId: const gmaps.MarkerId('selected-destination'),
        position: gmaps.LatLng(selectedMapLocation.latitude, selectedMapLocation.longitude),
        icon: gmaps.BitmapDescriptor.defaultMarkerWithHue(gmaps.BitmapDescriptor.hueViolet),
        infoWindow: gmaps.InfoWindow(title: selectedMapLocation.title),
      ));
    }
    if (_routeState.start != null) {
      final point = _routeState.start!;
      markers.add(_googleSimpleMarker('route-start', point, 'Início', gmaps.BitmapDescriptor.hueGreen));
    }
    if (_routeState.end != null) {
      final point = _routeState.end!;
      markers.add(_googleSimpleMarker('route-end', point, 'Fim', gmaps.BitmapDescriptor.hueRed));
    }
    if (navigationTarget != null) {
      markers.add(gmaps.Marker(
        markerId: const gmaps.MarkerId('navigation-target'),
        position: gmaps.LatLng(navigationTarget.latitude, navigationTarget.longitude),
        icon: gmaps.BitmapDescriptor.defaultMarkerWithHue(gmaps.BitmapDescriptor.hueRed),
        infoWindow: gmaps.InfoWindow(title: 'Destino: ${navigationTarget.label}'),
      ));
    }
    if (current != null) {
      markers.add(gmaps.Marker(
        markerId: const gmaps.MarkerId('current-position'),
        position: gmaps.LatLng(current.latitude, current.longitude),
        rotation: current.headingDegrees ?? 0,
        flat: true,
        anchor: const Offset(0.5, 0.5),
        icon: gmaps.BitmapDescriptor.defaultMarkerWithHue(gmaps.BitmapDescriptor.hueAzure),
        infoWindow: const gmaps.InfoWindow(title: 'Sua posição'),
      ));
    }
    return markers;
  }

  gmaps.Marker _googleSimpleMarker(
    String id, MapRoutePoint point, String title, double hue,
  ) => gmaps.Marker(
    markerId: gmaps.MarkerId(id),
    position: gmaps.LatLng(point.latitude, point.longitude),
    icon: gmaps.BitmapDescriptor.defaultMarkerWithHue(hue),
    infoWindow: gmaps.InfoWindow(title: title),
  );

  Set<gmaps.Polyline> _googlePolylines(List<List<LatLng>> routeSegments) {
    final palette = MapAppearancePolicy.palette(
      _resolvedMapAppearance(Theme.of(context).brightness),
    );
    final lines = <gmaps.Polyline>{};
    for (var index = 0; index < _cyclingRouteAlternatives.length; index++) {
      if (index == _selectedCyclingRouteIndex) continue;
      lines.add(gmaps.Polyline(
        polylineId: gmaps.PolylineId('cycling-alt-$index'),
        points: _cyclingRouteAlternatives[index].points
            .map((p) => gmaps.LatLng(p.latitude, p.longitude))
            .toList(growable: false),
        width: 4,
      ));
    }
    if (_previewTarget != null && _previewRoutes.isNotEmpty) {
      for (var index = 0; index < _previewRoutes.length; index++) {
        final route = _previewRoutes[index];
        lines.add(gmaps.Polyline(
          polylineId: gmaps.PolylineId('route-preview-$index'),
          points: route.points.map((p) =>
              gmaps.LatLng(p.latitude, p.longitude)).toList(growable: false),
          width: index == _previewIndex ? 8 : 4,
          color: index == _previewIndex ? const Color(0xFF00BFA5) : const Color(0xFF7A8897),
        ));
      }
    }
    if (_cyclingRoute != null) {
      final points = _cyclingRoute!.points
          .map((p) => gmaps.LatLng(p.latitude, p.longitude))
          .toList(growable: false);
      lines.add(gmaps.Polyline(
        polylineId: const gmaps.PolylineId('cycling-route-casing'),
        points: points, width: 7,
        color: palette.routeCasingColor.withValues(alpha: 0.72),
      ));
      lines.add(gmaps.Polyline(
        polylineId: const gmaps.PolylineId('cycling-route'),
        points: points, width: 4,
        color: palette.routeColor,
      ));
    }
    for (var index = 0; index < routeSegments.length; index++) {
      lines.add(gmaps.Polyline(
        polylineId: gmaps.PolylineId('route-$index'),
        points: routeSegments[index]
            .map((p) => gmaps.LatLng(p.latitude, p.longitude))
            .toList(growable: false),
        width: 3,
        color: palette.routeColor,
      ));
    }
    if (_rideSettings.roadOverlayEnabled && _roadSegments.isNotEmpty) {
      for (var index = 0; index < _roadSegments.length; index++) {
        final segment = _roadSegments[index];
        lines.add(gmaps.Polyline(
          polylineId: gmaps.PolylineId('road-$index'),
          points: segment.points
              .map((p) => gmaps.LatLng(p.latitude, p.longitude))
              .toList(growable: false),
          width: segment.kind == 'water' ? 3 : segment.kind == 'highway' ? 5 : 3,
        ));
      }
    }
    return lines;
  }
}
