part of 'map_monitoring_screen.dart';

class _MapWorkspaceModeShortcut extends StatelessWidget {
  const _MapWorkspaceModeShortcut({
    required this.label,
    required this.compact,
    required this.onPressed,
  });

  final String label;
  final bool compact;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) => Tooltip(
    message: 'Modo do mapa: $label',
    child: Material(
      color: const Color(0xF0081D31),
      borderRadius: BorderRadius.circular(24),
      child: InkWell(
        borderRadius: BorderRadius.circular(24),
        onTap: onPressed,
        child: SizedBox(
          height: MapUxPolicy.controlSize,
          width: compact ? 36 : 74,
          child: Row(mainAxisAlignment: MainAxisAlignment.center, children: [
            const Icon(Icons.explore_rounded, color: Color(0xFF19D2BC), size: 17),
            if (!compact) ...[
              const SizedBox(width: 3),
              Flexible(child: Text(label, maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: const TextStyle(color: Colors.white,
                  fontSize: 10, fontWeight: FontWeight.w700))),
            ],
          ]),
        ),
      ),
    ),
  );
}

class _MapBrandButton extends StatelessWidget {
  const _MapBrandButton({required this.onTap});

  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) => Tooltip(
    message: 'Uai Sentinela · configurações do mapa',
    child: Material(
      color: const Color(0xF0081D31),
      borderRadius: BorderRadius.circular(26),
      child: InkWell(
        borderRadius: BorderRadius.circular(26),
        onTap: onTap,
        child: SizedBox(
          width: 89,
          height: MapUxPolicy.controlSize,
          child: const Row(mainAxisAlignment: MainAxisAlignment.center, children: [
            Icon(Icons.terrain_rounded, size: 22, color: Color(0xFF19D2BC)),
            SizedBox(width: 3),
            Text('Uai Sentinela', style: TextStyle(color: Colors.white,
              fontWeight: FontWeight.w900, fontSize: 11)),
          ]),
        ),
      ),
    ),
  );
}

class _MapRouteOverview extends StatelessWidget {
  const _MapRouteOverview({
    required this.target,
    required this.route,
    required this.progress,
    required this.bikeEstimate,
    required this.speedReading,
    required this.onTap,
    this.compact = false,
  });

  final bool compact;
  final MapNavigationTarget target;
  final MapCyclingRoute? route;
  final MapNavigationProgress? progress;
  final BikeTripEstimate? bikeEstimate;
  final MapSpeedReading? speedReading;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final distance = progress?.remainingDistanceMeters ?? route?.distanceMeters;
    final seconds = bikeEstimate == null
        ? progress?.remainingDurationSeconds ?? route?.durationSeconds
        : distance == null || bikeEstimate!.preferences.averageSpeedKmh <= 0
            ? null
            : distance / 1000 / bikeEstimate!.preferences.averageSpeedKmh * 3600;
    final arrival = seconds != null && seconds.isFinite && seconds >= 0
        ? DateTime.now().add(Duration(seconds: seconds.round()))
        : null;
    final eta = arrival == null
        ? '--:--'
        : '${arrival.hour.toString().padLeft(2, '0')}:${arrival.minute.toString().padLeft(2, '0')}';
    final distanceLabel = distance == null
        ? 'Calculando rota'
        : '${(distance / 1000).toStringAsFixed(1)} km · '
          '${seconds == null ? '--' : '${(seconds / 60).round()} min'}';
    final liveSeconds = distance == null || speedReading == null ||
        speedReading!.kmh < 5 ? null : distance / 1000 / speedReading!.kmh * 3600;
    final liveArrival = liveSeconds == null ? null :
        DateTime.now().add(Duration(seconds: liveSeconds.round()));
    final liveEta = liveArrival == null ? null :
        '${liveArrival.hour.toString().padLeft(2, '0')}:'
        '${liveArrival.minute.toString().padLeft(2, '0')}';
    const accent = Color(0xFF10B9F5);
    return Material(
      color: const Color(0xF3071B2D),
      elevation: 6,
      borderRadius: BorderRadius.circular(16),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Container(
          decoration: BoxDecoration(
            border: Border(left: const BorderSide(color: accent, width: 4),
                top: BorderSide(color: accent.withValues(alpha: 0.25)),
                right: BorderSide(color: accent.withValues(alpha: 0.25)),
                bottom: BorderSide(color: accent.withValues(alpha: 0.25))),
            borderRadius: BorderRadius.circular(16),
          ),
          padding: EdgeInsets.symmetric(horizontal: compact ? 6 : 9),
          child: compact
              ? Row(children: [
                  const Icon(Icons.near_me_rounded, color: accent, size: 18),
                  const SizedBox(width: 5),
                  Expanded(child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text('Rota ativa', style: TextStyle(
                        color: accent, fontSize: 10, fontWeight: FontWeight.w900)),
                      Text(target.label, maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: const TextStyle(color: Colors.white, fontSize: 9.5)),
                      Text('$eta · $distanceLabel', maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: const TextStyle(color: Color(0xFFB6C8D7), fontSize: 9)),
                    ],
                  )),
                  const Icon(Icons.chevron_right_rounded, color: accent, size: 16),
                ])
              : Row(children: [
            const Icon(Icons.near_me_rounded, color: accent, size: 24),
            const SizedBox(width: 7),
            Expanded(
              flex: 5,
              child: Column(mainAxisAlignment: MainAxisAlignment.center,
                crossAxisAlignment: CrossAxisAlignment.start, children: [
                  const Text('Rota ativa', style: TextStyle(color: accent,
                    fontSize: 11, fontWeight: FontWeight.w900)),
                  Text(target.label, maxLines: 1, overflow: TextOverflow.ellipsis,
                    style: const TextStyle(color: Colors.white, fontSize: 10)),
                ]),
            ),
            const _MapOverviewDivider(),
            Tooltip(
              message: route?.ascentMeters == null
                  ? 'Sem dados de subida disponíveis nesta rota.'
                  : 'Desnível positivo: ${route!.ascentMeters!.round()} m. '
                    'Descida acumulada: ${route?.descentMeters?.round() ?? 0} m.',
              child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [
                const Text('Subidas', style: TextStyle(color: Color(0xFFB6C8D7), fontSize: 9)),
                Text(route?.ascentMeters == null
                    ? '--' : '${route!.ascentMeters!.round()} m',
                    style: const TextStyle(color: Colors.white,
                      fontSize: 15, fontWeight: FontWeight.w900)),
              ]),
            ),
            const SizedBox(width: 7),
            const _MapOverviewDivider(),
            const SizedBox(width: 7),
            Expanded(flex: 4, child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              crossAxisAlignment: CrossAxisAlignment.start, children: [
                const Text('Chegada', style: TextStyle(
                  color: Color(0xFFB6C8D7), fontSize: 9)),
                Text(eta, style: const TextStyle(color: Colors.white,
                  fontSize: 16, fontWeight: FontWeight.w900)),
                Text(distanceLabel, maxLines: 1, overflow: TextOverflow.ellipsis,
                  style: const TextStyle(color: Color(0xFFB6C8D7), fontSize: 9)),
                if (liveEta != null)
                  Text('Ritmo atual $liveEta', maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(color: Color(0xFF28C8EF), fontSize: 9)),
              ],
            )),
            const Icon(Icons.chevron_right_rounded, color: accent, size: 20),
          ]),
        ),
      ),
    );
  }
}

class _MapOverviewDivider extends StatelessWidget {
  const _MapOverviewDivider();

  @override
  Widget build(BuildContext context) => Container(
    height: 34, width: 1, margin: const EdgeInsets.symmetric(horizontal: 7),
    color: const Color(0xFF38546A),
  );
}

class _MapQuickViewBar extends StatelessWidget {
  const _MapQuickViewBar({
    required this.selected,
    required this.routeAvailable,
    required this.onSelected,
    this.compact = false,
  });

  final _MapQuickView? selected;
  final bool routeAvailable;
  final ValueChanged<_MapQuickView> onSelected;
  final bool compact;

  @override
  Widget build(BuildContext context) {
    return Material(
      elevation: 4,
      color: const Color(0xF2081D31),
      borderRadius: BorderRadius.circular(30),
      clipBehavior: Clip.antiAlias,
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          _MapQuickViewButton(
            label: 'Perto',
            icon: Icons.near_me_rounded,
            active: selected == _MapQuickView.near,
            onPressed: () => onSelected(_MapQuickView.near),
            compact: compact,
          ),
          _MapQuickViewButton(
            label: 'Região',
            icon: Icons.public_rounded,
            active: selected == _MapQuickView.region,
            onPressed: () => onSelected(_MapQuickView.region),
            compact: compact,
          ),
          _MapQuickViewButton(
            label: 'Rota',
            icon: Icons.route_rounded,
            active: selected == _MapQuickView.route,
            onPressed:
                routeAvailable ? () => onSelected(_MapQuickView.route) : null,
            compact: compact,
          ),
        ],
      ),
    );
  }
}

class _TravelModeChoiceCard extends StatelessWidget {
  const _TravelModeChoiceCard({
    required this.mode,
    required this.icon,
    required this.selected,
    required this.onTap,
  });

  final MapTravelMode mode;
  final IconData icon;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final borderColor = selected ? scheme.primary : scheme.outlineVariant;
    final background = selected
        ? scheme.primaryContainer.withValues(alpha: 0.55)
        : scheme.surfaceContainerLow;
    final foreground = selected ? scheme.onPrimaryContainer : scheme.onSurface;

    return SizedBox(
      height: 76,
      child: Material(
        color: background,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(14),
          side: BorderSide(
            color: borderColor,
            width: selected ? 1.6 : 1,
          ),
        ),
        clipBehavior: Clip.antiAlias,
        child: InkWell(
          onTap: onTap,
          child: Stack(
            children: [
              Center(
                child: Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 3, vertical: 8),
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Icon(icon, size: 27, color: foreground),
                      const SizedBox(height: 5),
                      FittedBox(
                        fit: BoxFit.scaleDown,
                        child: Text(
                          mode.label,
                          maxLines: 1,
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            fontSize: 11.5,
                            fontWeight: FontWeight.w800,
                            color: foreground,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
              if (selected)
                Positioned(
                  top: 5,
                  right: 5,
                  child: Icon(
                    Icons.check_circle_rounded,
                    size: 15,
                    color: scheme.primary,
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}

class _Navigation3DModePill extends StatelessWidget {
  const _Navigation3DModePill({
    required this.mode,
    required this.compact,
  });

  final MapTravelMode mode;
  final bool compact;

  IconData get _modeIcon => switch (mode) {
        MapTravelMode.bicycle => Icons.pedal_bike_rounded,
        MapTravelMode.motorcycle => Icons.two_wheeler_rounded,
        MapTravelMode.car => Icons.directions_car_filled_rounded,
        MapTravelMode.walking => Icons.directions_walk_rounded,
      };

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Material(
      elevation: 2,
      color: scheme.surface.withValues(alpha: 0.93),
      borderRadius: BorderRadius.circular(18),
      child: Padding(
        padding: EdgeInsets.symmetric(
          horizontal: compact ? 10 : 13,
          vertical: compact ? 7 : 9,
        ),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(
              Icons.view_in_ar_rounded,
              size: compact ? 18 : 20,
              color: scheme.primary,
            ),
            const SizedBox(width: 6),
            Text(
              'Navegação 3D',
              style: TextStyle(
                fontSize: compact ? 12 : 13,
                fontWeight: FontWeight.w900,
                color: scheme.onSurface,
              ),
            ),
            const SizedBox(width: 8),
            Container(
              width: 1,
              height: compact ? 18 : 20,
              color: scheme.outlineVariant,
            ),
            const SizedBox(width: 8),
            Icon(
              _modeIcon,
              size: compact ? 17 : 19,
              color: scheme.secondary,
            ),
            const SizedBox(width: 5),
            Text(
              mode.label,
              style: TextStyle(
                fontSize: compact ? 11 : 12,
                fontWeight: FontWeight.w800,
                color: scheme.onSurfaceVariant,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _MapQuickViewButton extends StatelessWidget {
  const _MapQuickViewButton({
    required this.label,
    required this.icon,
    required this.active,
    required this.onPressed,
    this.compact = false,
  });

  final String label;
  final IconData icon;
  final bool active;
  final VoidCallback? onPressed;
  final bool compact;

  @override
  Widget build(BuildContext context) {
    final enabled = onPressed != null;
    final foreground = !enabled
        ? Colors.white38
        : active ? Colors.white : const Color(0xFFC5D4E0);
    return Tooltip(
      message: label,
      child: InkWell(
        onTap: onPressed,
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 140),
          padding: EdgeInsets.symmetric(
            horizontal: compact ? 7 : 8,
            vertical: 6,
          ),
          color: active ? const Color(0xFF0D3955) : Colors.transparent,
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(icon, size: compact ? 16 : 17, color: foreground),
              const SizedBox(width: 4),
              Text(
                label,
                style: TextStyle(
                  fontSize: compact ? 9.5 : 11,
                  fontWeight: active ? FontWeight.w900 : FontWeight.w700,
                  color: foreground,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _QuickAudioSwitch extends StatelessWidget {
  const _QuickAudioSwitch({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.value,
    required this.onChanged,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final bool value;
  final ValueChanged<bool> onChanged;

  @override
  Widget build(BuildContext context) {
    return SwitchListTile.adaptive(
      contentPadding: EdgeInsets.zero,
      dense: true,
      secondary: Icon(icon, size: 20),
      title: Text(
        title,
        style: const TextStyle(fontWeight: FontWeight.w800),
      ),
      subtitle: Text(
        subtitle,
        maxLines: 2,
        overflow: TextOverflow.ellipsis,
        style: const TextStyle(fontSize: 11.5),
      ),
      value: value,
      onChanged: onChanged,
    );
  }
}

class _NearbyPointsBanner extends StatelessWidget {
  const _NearbyPointsBanner({
    required this.count,
    required this.loading,
    required this.offline,
    required this.routeActive,
    required this.points,
    required this.onTap,
    this.compact = false,
  });

  final bool compact;
  final int count;
  final bool loading;
  final bool offline;
  final bool routeActive;
  final List<RouteExplorerResult> points;
  final VoidCallback onTap;

  String _distance(double meters) {
    if (meters < 1000) return '${meters.toStringAsFixed(0)} m';
    return '${(meters / 1000).toStringAsFixed(1)} km';
  }

  String _categoryLabel(RouteExplorerCategory category) => switch (category) {
        RouteExplorerCategory.water => 'Água',
        RouteExplorerCategory.fuel => 'Posto',
        RouteExplorerCategory.restaurant => 'Comida',
        RouteExplorerCategory.market => 'Mercado',
        RouteExplorerCategory.health => 'Saúde',
        RouteExplorerCategory.camping => 'Camping',
        RouteExplorerCategory.stop => 'Parada',
        RouteExplorerCategory.workshop => 'Oficina',
        RouteExplorerCategory.viewpoint => 'Mirante',
        RouteExplorerCategory.waterfall => 'Cachoeira',
        RouteExplorerCategory.riverBridge => 'Rio/ponte',
      };

  String _summary() {
    if (points.isEmpty) {
      return 'Postos, comida, saúde, água e outros';
    }
    final sorted = List<RouteExplorerResult>.from(points)
      ..sort((a, b) => a.distanceMeters.compareTo(b.distanceMeters));
    final seen = <RouteExplorerCategory>{};
    final parts = <String>[];
    for (final item in sorted) {
      if (!seen.add(item.category)) continue;
      parts.add('${_categoryLabel(item.category)} ${_distance(item.distanceMeters)}');
      if (parts.length == 2) break;
    }
    return parts.isEmpty ? 'Pontos disponíveis no mapa' : parts.join(' · ');
  }

  @override
  Widget build(BuildContext context) {
    final badge = MapUxPolicy.compactCountBadge(count) ?? '0';
    final sourceLabel = offline ? 'Offline' : 'Online';
    final title = routeActive ? 'Próximos na rota' : 'Pontos próximos';
    final subtitle = count > 0 ? _summary() : 'Postos, comida, saúde, água e outros';

    return Material(
      elevation: 2,
      color: const Color(0xF3071B2D),
      borderRadius: BorderRadius.circular(16),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: EdgeInsets.symmetric(horizontal: compact ? 5 : 10, vertical: 4),
          child: Row(
            children: [
              Icon(
                Icons.location_on_rounded,
                size: compact ? 18 : 26,
                color: const Color(0xFF12BDFC),
              ),
              SizedBox(width: compact ? 3 : 7),
              Expanded(
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Flexible(
                          child: Text(
                            title,
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            style: TextStyle(
                              color: Colors.white,
                              fontSize: compact ? 10.5 : 12.5,
                              fontWeight: FontWeight.w900,
                            ),
                          ),
                        ),
                        if (loading) ...[
                          const SizedBox(width: 6),
                          const SizedBox(
                            width: 11,
                            height: 11,
                            child: CircularProgressIndicator(strokeWidth: 1.6),
                          ),
                        ],
                      ],
                    ),
                    Text(
                      subtitle,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                          style: TextStyle(color: const Color(0xFFB6C8D7),
                            fontSize: compact ? 8.5 : 9.5),
                    ),
                  ],
                ),
              ),
              SizedBox(width: compact ? 2 : 6),
              Container(
                constraints: const BoxConstraints(minWidth: 24),
                padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
                decoration: BoxDecoration(
                  color: const Color(0xFF007C72),
                  borderRadius: BorderRadius.circular(9),
                ),
                child: Text(
                  badge,
                  textAlign: TextAlign.center,
                  style: TextStyle(
                    color: Colors.white,
                    fontSize: 10,
                    fontWeight: FontWeight.w900,
                  ),
                ),
              ),
              if (!compact) ...[
              const SizedBox(width: 5),
              Container(
                padding: const EdgeInsets.symmetric(horizontal: 5, vertical: 2),
                decoration: BoxDecoration(
                  color: const Color(0xFF123D54),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Text(
                  sourceLabel,
                  style: TextStyle(
                    color: Colors.white,
                    fontSize: 8.5,
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ),
              const SizedBox(width: 2),
              const Icon(
                Icons.chevron_right_rounded,
                size: 19,
                color: Colors.white,
              ),
              ],
            ],
          ),
        ),
      ),
    );
  }
}

