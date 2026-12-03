part of 'map_monitoring_screen.dart';

class _SelectedPoiCard extends StatelessWidget {
  const _SelectedPoiCard({
    required this.item,
    required this.distanceLabel,
    required this.icon,
    required this.onClose,
    required this.onDetails,
    required this.onAddStop,
    required this.onNavigate,
    this.compact = false,
  });

  final RouteExplorerResult item;
  final String distanceLabel;
  final IconData icon;
  final VoidCallback onClose;
  final VoidCallback onDetails;
  final VoidCallback onAddStop;
  final VoidCallback onNavigate;
  final bool compact;

  @override
  Widget build(BuildContext context) {
    final subtitle = item.subtitle.trim().isNotEmpty
        ? item.subtitle.trim()
        : item.category.label;

    return Material(
      elevation: 9,
      color: const Color(0xF8082033),
      borderRadius: BorderRadius.circular(20),
      clipBehavior: Clip.antiAlias,
      child: Padding(
        padding: EdgeInsets.fromLTRB(
          compact ? 10 : 12,
          compact ? 9 : 11,
          compact ? 8 : 10,
          compact ? 9 : 11,
        ),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Container(
                  width: compact ? 45 : 62,
                  height: compact ? 45 : 62,
                  decoration: BoxDecoration(color: const Color(0xFF154962),
                    borderRadius: BorderRadius.circular(13)),
                  child: Icon(
                    icon,
                    size: compact ? 23 : 28,
                    color: const Color(0xFF28C8EF),
                  ),
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: InkWell(
                    onTap: onDetails,
                    borderRadius: BorderRadius.circular(10),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          item.category.label,
                          style: const TextStyle(color: Color(0xFFADBED0), fontSize: 10),
                        ),
                        Text(
                          item.title,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: const TextStyle(color: Colors.white,
                            fontWeight: FontWeight.w900,
                            fontSize: 14,
                          ),
                        ),
                        const SizedBox(height: 2),
                        Text(
                          subtitle,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: const TextStyle(color: Color(0xFFB7CBD9), fontSize: 11),
                        ),
                        const SizedBox(height: 2),
                        Text(
                          'Aprox. $distanceLabel · '
                          '${RouteExplorerPoiProvenance.sourceLabel(item)}',
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: const TextStyle(color: Color(0xFFB7CBD9), fontSize: 11),
                        ),
                      ],
                    ),
                  ),
                ),
                IconButton(
                  tooltip: 'Fechar',
                  visualDensity: VisualDensity.compact,
                  constraints: const BoxConstraints.tightFor(
                    width: 34,
                    height: 34,
                  ),
                  onPressed: onClose,
                  icon: const Icon(Icons.close_rounded, size: 20, color: Colors.white),
                ),
              ],
            ),
            const SizedBox(height: 8),
            Row(
              children: [
                Expanded(
                  child: OutlinedButton.icon(
                    onPressed: onDetails,
                    style: OutlinedButton.styleFrom(visualDensity: VisualDensity.compact,
                      foregroundColor: const Color(0xFF29C0F6)),
                    icon: const Icon(Icons.info_outline_rounded, size: 18),
                    label: const Text('Detalhes'),
                  ),
                ),
                const SizedBox(width: 4),
                Expanded(child: OutlinedButton.icon(
                  onPressed: onAddStop,
                  style: OutlinedButton.styleFrom(visualDensity: VisualDensity.compact,
                    foregroundColor: const Color(0xFF29C0F6)),
                  icon: const Icon(Icons.bookmark_add_outlined, size: 17),
                  label: const Text('Parada', style: TextStyle(fontSize: 11)),
                )),
                const SizedBox(width: 4),
                Expanded(
                  child: FilledButton.icon(
                    onPressed: onNavigate,
                    style: FilledButton.styleFrom(
                      visualDensity: VisualDensity.compact,
                      backgroundColor: const Color(0xFF0CB7F4),
                      foregroundColor: const Color(0xFF061B2B),
                    ),
                    icon: const Icon(Icons.navigation_rounded, size: 18),
                    label: const Text('Navegar', style: TextStyle(fontSize: 11)),
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _SelectedMapLocationCard extends StatelessWidget {
  const _SelectedMapLocationCard({
    required this.item,
    required this.distanceLabel,
    required this.onClose,
    required this.onDetails,
    required this.onNavigate,
    required this.onAddStop,
  });

  final MapDestinationSearchResult item;
  final String distanceLabel;
  final VoidCallback onClose;
  final VoidCallback onDetails;
  final VoidCallback onNavigate;
  final VoidCallback onAddStop;

  @override
  Widget build(BuildContext context) {
    final identifying = item.title == 'Identificando local…';
    return Material(
      elevation: 9,
      color: const Color(0xF8082033),
      borderRadius: BorderRadius.circular(20),
      clipBehavior: Clip.antiAlias,
      child: Padding(
        padding: const EdgeInsets.fromLTRB(12, 11, 10, 11),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Container(
                  width: 62,
                  height: 62,
                  decoration: BoxDecoration(color: const Color(0xFF154962),
                    borderRadius: BorderRadius.circular(13)),
                  child: Icon(
                    item.poiCategory == null
                        ? Icons.place_rounded
                        : Icons.location_on_rounded,
                    color: const Color(0xFF28C8EF),
                  ),
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: InkWell(onTap: identifying ? null : onDetails,
                    child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(item.kind.label,
                        style: const TextStyle(color: Color(0xFFADBED0), fontSize: 10)),
                      Text(
                        item.title,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: const TextStyle(color: Colors.white,
                          fontWeight: FontWeight.w900,
                          fontSize: 14,
                        ),
                      ),
                      const SizedBox(height: 2),
                      Text(
                        item.subtitle.trim().isEmpty
                            ? '${item.latitude.toStringAsFixed(5)}, ${item.longitude.toStringAsFixed(5)}'
                            : item.subtitle.trim(),
                        maxLines: 2,
                        overflow: TextOverflow.ellipsis,
                        style: const TextStyle(color: Color(0xFFB7CBD9), fontSize: 11),
                      ),
                      const SizedBox(height: 2),
                      Text(
                        '$distanceLabel · ${item.kind.label}',
                        style: const TextStyle(color: Color(0xFFB7CBD9), fontSize: 11),
                      ),
                    ],
                  )),
                ),
                if (identifying)
                  const Padding(
                    padding: EdgeInsets.all(8),
                    child: SizedBox.square(
                      dimension: 18,
                      child: CircularProgressIndicator(strokeWidth: 2),
                    ),
                  )
                else
                  IconButton(
                    tooltip: 'Fechar',
                    visualDensity: VisualDensity.compact,
                    constraints: const BoxConstraints.tightFor(
                      width: 34,
                      height: 34,
                    ),
                    onPressed: onClose,
                    icon: const Icon(Icons.close_rounded, size: 20, color: Colors.white),
                  ),
              ],
            ),
            if (!identifying) ...[
              const SizedBox(height: 8),
              Row(
                children: [
                  Expanded(child: OutlinedButton.icon(
                    onPressed: onDetails,
                    style: OutlinedButton.styleFrom(visualDensity: VisualDensity.compact,
                      foregroundColor: const Color(0xFF29C0F6)),
                    icon: const Icon(Icons.info_outline_rounded, size: 17),
                    label: const Text('Detalhes', style: TextStyle(fontSize: 11)),
                  )),
                  const SizedBox(width: 4),
                  Expanded(
                    child: OutlinedButton.icon(
                      onPressed: onAddStop,
                      style: OutlinedButton.styleFrom(
                        visualDensity: VisualDensity.compact,
                        foregroundColor: const Color(0xFF29C0F6),
                      ),
                      icon: const Icon(Icons.bookmark_add_outlined, size: 17),
                      label: const Text('Parada', style: TextStyle(fontSize: 11)),
                    ),
                  ),
                  const SizedBox(width: 4),
                  Expanded(
                    child: FilledButton.icon(
                      onPressed: onNavigate,
                      style: FilledButton.styleFrom(
                        visualDensity: VisualDensity.compact,
                        backgroundColor: const Color(0xFF0CB7F4),
                        foregroundColor: const Color(0xFF061B2B),
                      ),
                      icon: const Icon(Icons.navigation_rounded, size: 18),
                      label: const Text('Navegar', style: TextStyle(fontSize: 11)),
                    ),
                  ),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _OfflineAreaWarning extends StatelessWidget {
  const _OfflineAreaWarning({required this.onTap, required this.status});

  final VoidCallback onTap;
  final OfflineMapCoverageState status;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Material(
      color: scheme.errorContainer.withValues(alpha: 0.94),
      borderRadius: BorderRadius.circular(16),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(16),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(Icons.wrong_location_rounded, size: 16, color: scheme.onErrorContainer),
              const SizedBox(width: 5),
              Text(
                OfflineMapCoveragePolicy.warningLabel(status),
                style: TextStyle(
                  color: scheme.onErrorContainer,
                  fontSize: 11,
                  fontWeight: FontWeight.w900,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _LiveRouteElapsedPill extends StatefulWidget {
  const _LiveRouteElapsedPill({required this.routeState});

  final MapRouteService routeState;

  @override
  State<_LiveRouteElapsedPill> createState() => _LiveRouteElapsedPillState();
}

class _LiveRouteElapsedPillState extends State<_LiveRouteElapsedPill> {
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _timer = Timer.periodic(const Duration(seconds: 1), (_) {
      if (!mounted || !widget.routeState.recording || widget.routeState.paused) {
        return;
      }
      setState(() {});
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  String _format(Duration value) {
    final hours = value.inHours.toString().padLeft(2, '0');
    final minutes = (value.inMinutes % 60).toString().padLeft(2, '0');
    final seconds = (value.inSeconds % 60).toString().padLeft(2, '0');
    return '$hours:$minutes:$seconds';
  }

  @override
  Widget build(BuildContext context) {
    return Text(
      _format(widget.routeState.elapsed),
      style: const TextStyle(
        fontSize: 12,
        fontWeight: FontWeight.w900,
      ),
    );
  }
}

/// Visão de rota, sem alterar o estado de navegação nem ligar gravação.
/// Amostra esquemática para distinguir estilos sem baixar tiles nem usar API key.
/// Não é uma miniatura georreferenciada ou uma promessa de cobertura offline.
class _MapStyleThumbnailPainter extends CustomPainter {
  const _MapStyleThumbnailPainter(this.style);

  final MapStylePreset style;

  @override
  void paint(Canvas canvas, Size size) {
    final background = switch (style) {
      MapStylePreset.standard => const Color(0xFFE9EEE7),
      MapStylePreset.bikeTravel => const Color(0xFFDCEBB9),
      MapStylePreset.terrain => const Color(0xFFC7D9A5),
      MapStylePreset.topographic => const Color(0xFFE0D6B6),
      MapStylePreset.satellite => const Color(0xFF697854),
    };
    canvas.drawRect(Offset.zero & size, Paint()..color = background);
    final land = Paint()
      ..color = style == MapStylePreset.satellite
          ? const Color(0xFF8E7958)
          : const Color(0xFF8BBA85).withValues(alpha: 0.48);
    final hill = ui.Path()
      ..moveTo(0, size.height * 0.72)
      ..lineTo(size.width * 0.26, size.height * 0.35)
      ..lineTo(size.width * 0.65, size.height * 0.61)
      ..lineTo(size.width, size.height * 0.22)
      ..lineTo(size.width, size.height)
      ..lineTo(0, size.height)
      ..close();
    canvas.drawPath(hill, land);
    if (style != MapStylePreset.satellite) {
      final stream = Paint()
        ..color = const Color(0xFF6DA8CF)
        ..strokeWidth = 3
        ..style = PaintingStyle.stroke;
      canvas.drawPath(ui.Path()
        ..moveTo(0, 11)
        ..quadraticBezierTo(size.width * 0.4, 2, size.width * 0.6, 24)
        ..quadraticBezierTo(size.width * 0.8, 33, size.width, 21), stream);
    }
    if (style == MapStylePreset.topographic ||
        style == MapStylePreset.terrain) {
      final contour = Paint()
        ..color = const Color(0xFF826E45).withValues(alpha: 0.55)
        ..style = PaintingStyle.stroke
        ..strokeWidth = 0.8;
      for (var i = 0; i < 3; i++) {
        final y = 6.0 + i * 9;
        canvas.drawPath(ui.Path()
          ..moveTo(0, y)
          ..quadraticBezierTo(size.width * 0.32, y + 13, size.width, y + 2),
          contour);
      }
    }
    final road = Paint()
      ..color = style == MapStylePreset.satellite
          ? const Color(0xFFDFCFB0)
          : const Color(0xFFFFFEFA)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 4;
    final route = ui.Path()
      ..moveTo(7, size.height)
      ..lineTo(size.width * 0.34, size.height * 0.45)
      ..lineTo(size.width * 0.72, size.height * 0.6)
      ..lineTo(size.width - 4, 0);
    canvas.drawPath(route, road);
    canvas.drawPath(route, Paint()
      ..color = style == MapStylePreset.bikeTravel
          ? const Color(0xFF008D86)
          : const Color(0xFFA39E84)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.3);
  }

  @override
  bool shouldRepaint(covariant _MapStyleThumbnailPainter oldDelegate) =>
      oldDelegate.style != style;
}

