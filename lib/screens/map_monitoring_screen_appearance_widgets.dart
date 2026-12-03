part of 'map_monitoring_screen.dart';

extension _MapRasterAppearance on _MapMonitoringScreenState {
  MapAppearancePreset _resolvedMapAppearance(Brightness brightness) =>
      MapAppearancePolicy.resolve(
        mode: _mapViewSettings.appearanceMode,
        manualPreset: _mapViewSettings.appearancePreset,
        platformBrightness: brightness,
        now: DateTime.now(),
      );

  Widget _applyRasterAppearance(
    Widget layer,
    MapAppearancePreset appearance,
  ) {
    if (_mapViewSettings.stylePreset == MapStylePreset.satellite) return layer;
    final matrix = MapAppearancePolicy.palette(appearance).rasterColorMatrix;
    if (matrix == null) return layer;
    return ColorFiltered(
      colorFilter: ColorFilter.matrix(matrix),
      child: layer,
    );
  }

  _OnlineMapLayerSpec get _onlineMapLayerSpec {
    final selected = _mapViewSettings.stylePreset;
    switch (selected) {
      case MapStylePreset.standard:
        return const _OnlineMapLayerSpec(
          urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
          maxNativeZoom: 19,
          attribution: '© OpenStreetMap contributors',
        );
      case MapStylePreset.bikeTravel:
        final stadia = _offlineMaps.stadiaRasterTileTemplate('outdoors');
        if (stadia != null) {
          return _OnlineMapLayerSpec(
            urlTemplate: stadia,
            maxNativeZoom: 20,
            attribution: '© Stadia Maps · OpenMapTiles · OpenStreetMap',
          );
        }
        return const _OnlineMapLayerSpec(
          urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
          maxNativeZoom: 19,
          attribution: 'Bike/Viagem · © OpenStreetMap contributors',
        );
      case MapStylePreset.terrain:
        final stadia = _offlineMaps.stadiaRasterTileTemplate('stamen_terrain');
        if (stadia != null) {
          return _OnlineMapLayerSpec(
            urlTemplate: stadia,
            maxNativeZoom: 20,
            attribution:
                '© Stadia Maps · Stamen Design · OpenMapTiles · OpenStreetMap',
          );
        }
        return const _OnlineMapLayerSpec(
          urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
          maxNativeZoom: 19,
          attribution: 'Terreno indisponível · © OpenStreetMap contributors',
        );
      case MapStylePreset.topographic:
        return const _OnlineMapLayerSpec(
          urlTemplate: 'https://{s}.tile.opentopomap.org/{z}/{x}/{y}.png',
          maxNativeZoom: 17,
          subdomains: <String>['a', 'b', 'c'],
          attribution:
              '© OpenStreetMap contributors, SRTM · © OpenTopoMap (CC-BY-SA)',
        );
      case MapStylePreset.satellite:
        final stadia = _offlineMaps.stadiaRasterTileTemplate(
          'alidade_satellite',
          extension: 'jpg',
        );
        if (stadia != null) {
          return _OnlineMapLayerSpec(
            urlTemplate: stadia,
            maxNativeZoom: 20,
            attribution:
                '© Stadia Maps · imagery providers · OpenMapTiles · OpenStreetMap',
          );
        }
        return const _OnlineMapLayerSpec(
          urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
          maxNativeZoom: 19,
          attribution: 'Satélite indisponível · © OpenStreetMap contributors',
        );
    }
  }
}
