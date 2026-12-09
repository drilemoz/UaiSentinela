import 'package:flutter/material.dart';

import '../../widgets/uaisentinela_ui.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';

import '../../services/offline_map_service.dart';
import '../../services/retained_mbtiles_tile_provider.dart';

/// Uma posição enviada voluntariamente; nunca representa acompanhamento ao vivo.
class RemotePositionMap extends StatefulWidget {
  const RemotePositionMap({super.key, required this.position});
  final Map<Object?, Object?> position;
  @override
  State<RemotePositionMap> createState() => _RemotePositionMapState();
}

class _RemotePositionMapState extends State<RemotePositionMap> {
  RetainedMbTilesTileProvider? _provider;
  bool _loading = true;
  double _zoom = 14;
  double _min = 0;
  double _max = 19;
  LatLng get _point => LatLng((widget.position['latitude'] as num).toDouble(), (widget.position['longitude'] as num).toDouble());
  @override
  void initState() { super.initState(); _open(); }
  Future<void> _open() async {
    RetainedMbTilesTileProvider? provider;
    try {
      final maps = OfflineMapService.instance;
      await maps.initialize();
      final pack = maps.activePackage;
      if (pack != null && pack.contains(latitude: _point.latitude, longitude: _point.longitude)) {
        provider = RetainedMbTilesTileProvider.fromPath(path: pack.path);
        final meta = provider.delegate.mbtiles.getMetadata();
        _min = (meta.minZoom ?? 0).floor().clamp(0, 22).toDouble();
        _max = (meta.maxZoom ?? 19).ceil().clamp(_min.toInt(), 22).toDouble();
        _zoom = 14.0.clamp(_min, _max).toDouble();
      }
    } catch (_) { provider?.release(); provider = null; }
    if (!mounted) { provider?.release(); return; }
    setState(() { _provider = provider; _loading = false; });
  }
  @override
  void dispose() { _provider?.release(); super.dispose(); }
  @override
  Widget build(BuildContext context) {
    final point = _point;
    final provider = _provider;
    final timestamp = DateTime.fromMillisecondsSinceEpoch((widget.position['updatedMs'] as num).toInt()).toLocal();
    return Scaffold(appBar: const UaiSentinelaModuleHeader(title: 'Posição enviada'), body: SafeArea(child: Column(children: [
      Padding(padding: const EdgeInsets.all(12), child: Text('Posição pontual, não ao vivo. $timestamp\n${point.latitude.toStringAsFixed(5)}, ${point.longitude.toStringAsFixed(5)} · precisão ${(widget.position['accuracyM'] as num).toStringAsFixed(0)} m')),
      if (_loading) const LinearProgressIndicator() else if (provider == null)
        const Padding(padding: EdgeInsets.all(16), child: Text('Não há pacote offline ativo com cobertura confirmada. Baixe ou selecione a região no gerenciador de mapas. Nenhuma consulta à internet será feita.')),
      if (provider != null) Expanded(child: FlutterMap(options: MapOptions(initialCenter: point, initialZoom: _zoom, minZoom: _min, maxZoom: _max), children: [
        TileLayer(tileProvider: provider, minNativeZoom: _min.toInt(), maxNativeZoom: _max.toInt()),
        MarkerLayer(markers: [Marker(point: point, width: 44, height: 44, child: Icon(Icons.location_on, color: Theme.of(context).colorScheme.error, size: 42))]),
      ])),
    ])));
  }
}
