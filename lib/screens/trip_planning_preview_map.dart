part of 'trip_planning_screen.dart';

extension _TripPreviewMap on _TripPlanningScreenState {
  Widget _routeMap(PlannedBikeTrip trip) {
    final route = trip.selectedRoute;
    final points = route.points;
    if (points.length < 2) {
      return const Padding(
        padding: EdgeInsets.all(12),
        child: Text('Traçado insuficiente para exibir o mapa da rota.'),
      );
    }
    final routePoints = points.length <= 1200 ? points : <LatLng>[
      for (var i = 0; i < points.length; i += (points.length / 1200).ceil()) points[i],
      points.last,
    ];
    final offlinePois = _offlinePoisOnRoute(route);
    final stageStops = _plan(trip).days;
    final provider = _previewOfflineTileProvider;
    return ClipRRect(
      borderRadius: BorderRadius.circular(16),
      child: SizedBox(height: 290, child: ColoredBox(
        color: Theme.of(context).colorScheme.surfaceContainerHighest,
        child: FlutterMap(
          key: ValueKey('${_draft?.id}-${_draft?.selectedIndex}-'
              '$_showOnlineBaseMap-$_previewOfflineMapId'),
          options: MapOptions(
            initialCameraFit: CameraFit.coordinates(
              coordinates: routePoints,
              padding: const EdgeInsets.all(32),
              minZoom: 2,
              maxZoom: 14,
            ),
          ),
          children: [
            if (!_showOnlineBaseMap && provider != null)
              TileLayer(
                key: ValueKey('planning-offline-$_previewOfflineMapId'),
                tileProvider: provider,
                minNativeZoom: _previewMinZoom,
                maxNativeZoom: _previewMaxZoom,
              ),
            if (_showOnlineBaseMap)
              TileLayer(
                urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                userAgentPackageName: 'alsistemas.uaisentinela',
                maxNativeZoom: 19,
              ),
            PolylineLayer(polylines: [
              Polyline(points: routePoints,
                color: Theme.of(context).colorScheme.primary, strokeWidth: 5),
            ]),
            if (offlinePois.isNotEmpty)
              MarkerLayer(markers: [
                for (final poi in offlinePois)
                  Marker(
                    point: LatLng(poi.latitude, poi.longitude),
                    width: 28, height: 28,
                    child: Tooltip(
                      message: '${poi.title} · ${poi.category.label} (salvo)',
                      child: InkWell(
                        onTap: () => _notify('${poi.title} · ${poi.category.label} · pacote offline'),
                        child: const Icon(Icons.place_rounded,
                          color: Colors.deepOrange, size: 22),
                      ),
                    ),
                  ),
              ]),
            if (trip.places.isNotEmpty)
              MarkerLayer(markers: [
                for (final match in _nearbyRoutePlaces(trip).take(32))
                  Marker(
                    point: LatLng(match.place.latitude, match.place.longitude),
                    width: 28, height: 28,
                    child: Tooltip(
                      message: '${match.place.title} · ${match.place.kind.label}',
                      child: InkWell(
                        onTap: () => _notify('${match.place.title} · ${match.place.kind.label} '
                            '· proximidade em linha reta, acesso não verificado'),
                        child: const Icon(Icons.location_city_rounded,
                          color: Colors.indigo, size: 22),
                      ),
                    ),
                  ),
              ]),
            // Marcação dos finais de etapa usando dados da própria viagem.
            // Corresponde ao plano atual; não pressupõe pernoite disponível.
            if (stageStops.length > 1)
              MarkerLayer(markers: [
                for (final day in stageStops.take(80))
                  if (day.day < stageStops.length)
                    Marker(
                      point: LatLng(day.stopLatitude, day.stopLongitude),
                      width: 35, height: 35,
                      child: Tooltip(
                        message: 'Dia ${day.day}: ${day.stopLabel} '
                            '${day.usesKnownPlace ? '(local candidato)' : '(parada aproximada)'}',
                        child: InkWell(
                          onTap: () => _notify('Parada do dia ${day.day}: '
                              '${day.stopLabel}. Confirme acesso e segurança.'),
                          child: CircleAvatar(
                            radius: 14,
                            backgroundColor: Theme.of(context).colorScheme.primaryContainer,
                            child: Text('${day.day}', style: TextStyle(
                              color: Theme.of(context).colorScheme.onPrimaryContainer,
                              fontWeight: FontWeight.bold, fontSize: 12,
                            )),
                          ),
                        ),
                      ),
                    ),
              ]),
            MarkerLayer(markers: [
              Marker(point: points.first, width: 32, height: 32,
                  child: const Icon(Icons.trip_origin_rounded,
                    color: Colors.green, size: 28)),
              Marker(point: points.last, width: 32, height: 32,
                  child: const Icon(Icons.location_on_rounded,
                    color: Colors.red, size: 32)),
            ]),
            if (_showOnlineBaseMap)
              ExpandableAttributionLayer(
                expandedBuilder: (_) => const Text(
                  '© OpenStreetMap contributors',
                ),
              ),
          ],
        ),
      )),
    );
  }
}
