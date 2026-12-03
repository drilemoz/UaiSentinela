part of 'map_monitoring_screen.dart';

class _NavigationBanner extends StatelessWidget {
  const _NavigationBanner({
    required this.target,
    required this.distanceMeters,
    required this.bearingDegrees,
    required this.roadRoute,
    required this.routeAlternatives,
    required this.selectedRouteIndex,
    required this.guidance,
    required this.positionFresh,
    required this.bikeEstimate,
    required this.bikeTripPlan,
    required this.bikeTripPlanLoading,
    required this.loadingRoadRoute,
    required this.fallbackMessage,
    required this.networkOffline,
    required this.compact,
    required this.minimized,
    this.docked = false,
    this.recordControl,
    required this.following,
    required this.nearbyPoints,
    required this.onRouteSelected,
    required this.onToggleMinimized,
    required this.onFollowRequested,
    required this.onTripPlan,
    required this.onEditBikePace,
    required this.onStop,
  });

  final MapNavigationTarget target;
  final double? distanceMeters;
  final double? bearingDegrees;
  final MapCyclingRoute? roadRoute;
  final List<MapCyclingRoute> routeAlternatives;
  final int selectedRouteIndex;
  final MapNavigationProgress? guidance;
  final bool positionFresh;
  final BikeTripEstimate? bikeEstimate;
  final BikeTripPlan? bikeTripPlan;
  final bool bikeTripPlanLoading;
  final bool loadingRoadRoute;
  final String? fallbackMessage;
  final bool networkOffline;
  final bool compact;
  final bool minimized;
  final bool docked;
  final Widget? recordControl;
  final bool following;
  final List<RouteExplorerResult> nearbyPoints;
  final ValueChanged<int> onRouteSelected;
  final VoidCallback onToggleMinimized;
  final VoidCallback? onFollowRequested;
  final VoidCallback? onTripPlan;
  final VoidCallback? onEditBikePace;
  final VoidCallback onStop;

  String _distance(double? meters) {
    if (meters == null) return '--';
    if (meters < 1000) return '${meters.toStringAsFixed(0)} m';
    return '${(meters / 1000).toStringAsFixed(1)} km';
  }

  String _duration(double seconds) {
    final minutes = (seconds / 60).round();
    if (minutes < 60) return '$minutes min';
    final hours = minutes ~/ 60;
    final rest = minutes % 60;
    return rest == 0 ? '${hours}h' : '${hours}h${rest.toString().padLeft(2, '0')}';
  }

  String _bikeDurationForDistance(double meters) {
    final estimate = bikeEstimate;
    if (estimate == null) return '--';
    final speed = estimate.preferences.averageSpeedKmh;
    if (speed <= 0) return '--';
    final seconds = (meters / 1000 / speed * 3600).round();
    return _duration(seconds.toDouble());
  }

  String _bearing(double? degrees) {
    if (degrees == null || !degrees.isFinite) return '--';
    const labels = <String>['N', 'NE', 'L', 'SE', 'S', 'SO', 'O', 'NO'];
    final normalized = ((degrees % 360) + 360) % 360;
    final index = ((normalized + 22.5) ~/ 45) % 8;
    return '${labels[index]} ${normalized.toStringAsFixed(0)}°';
  }

  String _cleanInstruction(String value) {
    final trimmed = value.trim();
    if (trimmed.endsWith('.') || trimmed.endsWith(':')) {
      return trimmed.substring(0, trimmed.length - 1);
    }
    return trimmed;
  }

  IconData _maneuverIcon(String text) {
    final value = text.toLowerCase();
    if (value.contains('esquerda')) return Icons.turn_left_rounded;
    if (value.contains('direita')) return Icons.turn_right_rounded;
    if (value.contains('retorno') || value.contains('volte')) {
      return Icons.u_turn_left_rounded;
    }
    if (value.contains('destino') || value.contains('chegou')) {
      return Icons.flag_rounded;
    }
    return Icons.navigation_rounded;
  }

  RouteExplorerResult? _nearest(Set<RouteExplorerCategory> categories) {
    RouteExplorerResult? best;
    for (final item in nearbyPoints) {
      if (!categories.contains(item.category)) continue;
      if (best == null || item.distanceMeters < best.distanceMeters) {
        best = item;
      }
    }
    return best;
  }

  String _routeDuration(MapCyclingRoute route) {
    final estimate = bikeEstimate;
    if (estimate != null && estimate.preferences.averageSpeedKmh > 0) {
      final seconds = route.distanceMeters / 1000 /
          estimate.preferences.averageSpeedKmh * 3600;
      return _duration(seconds);
    }
    return _duration(route.durationSeconds);
  }

  String _routeDelta(MapCyclingRoute route) {
    if (routeAlternatives.isEmpty ||
        selectedRouteIndex < 0 ||
        selectedRouteIndex >= routeAlternatives.length) {
      return '';
    }
    final selected = routeAlternatives[selectedRouteIndex];
    final distanceDelta = route.distanceMeters - selected.distanceMeters;
    final selectedSeconds = bikeEstimate != null &&
            bikeEstimate!.preferences.averageSpeedKmh > 0
        ? selected.distanceMeters / 1000 /
            bikeEstimate!.preferences.averageSpeedKmh * 3600
        : selected.durationSeconds;
    final routeSeconds = bikeEstimate != null &&
            bikeEstimate!.preferences.averageSpeedKmh > 0
        ? route.distanceMeters / 1000 /
            bikeEstimate!.preferences.averageSpeedKmh * 3600
        : route.durationSeconds;
    final timeDeltaMinutes = ((routeSeconds - selectedSeconds) / 60).round();
    if (distanceDelta.abs() < 50 && timeDeltaMinutes.abs() < 1) return 'Atual';
    final distanceText = distanceDelta.abs() < 50
        ? null
        : '${distanceDelta >= 0 ? '+' : '−'}${_distance(distanceDelta.abs())}';
    final timeText = timeDeltaMinutes == 0
        ? null
        : '${timeDeltaMinutes >= 0 ? '+' : '−'}${timeDeltaMinutes.abs()} min';
    return <String>[?distanceText, ?timeText].join(' · ');
  }

  Widget _navigationSmallButton({
    required String tooltip,
    required IconData icon,
    VoidCallback? onPressed,
  }) => IconButton(
    tooltip: tooltip,
    onPressed: onPressed,
    visualDensity: VisualDensity.compact,
    padding: EdgeInsets.zero,
    constraints: const BoxConstraints.tightFor(width: 30, height: 27),
    icon: Icon(icon, size: 20),
  );

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final progress = positionFresh ? guidance : null;
    final route = roadRoute;
    final warning = fallbackMessage != null || networkOffline || !positionFresh;

    final currentInstruction = !positionFresh
        ? 'Aguardando localização GPS'
        : progress?.arrived == true
            ? 'Destino alcançado'
            : progress?.currentInstruction ?? target.label;
    final nextManeuver = progress?.nextInstruction;
    final nextManeuverDistance = progress?.distanceToNextManeuverMeters;
    final hasUpcomingManeuver = progress?.arrived != true &&
        nextManeuver != null &&
        nextManeuverDistance != null;

    final primaryInstruction = !positionFresh
        ? currentInstruction
        : hasUpcomingManeuver
        ? '${_cleanInstruction(nextManeuver)} em ${_distance(nextManeuverDistance)}'
        : currentInstruction;

    late final String secondaryInstruction;
    if (!positionFresh) {
      secondaryInstruction = 'Orientações pausadas até receber nova posição.';
    } else if (progress?.arrived == true) {
      secondaryInstruction = 'Você chegou ao destino.';
    } else if (fallbackMessage != null) {
      secondaryInstruction = fallbackMessage!;
    } else if (loadingRoadRoute && route != null) {
      secondaryInstruction = 'Recalculando rota…';
    } else if (hasUpcomingManeuver) {
      secondaryInstruction = currentInstruction;
    } else if (loadingRoadRoute) {
      secondaryInstruction = 'Calculando rota de ${target.travelMode.routeLabel}…';
    } else if (route != null) {
      secondaryInstruction = 'Siga pela rota destacada até o destino.';
    } else {
      secondaryInstruction =
          '${_distance(distanceMeters)} · ${_bearing(bearingDegrees)} · direção direta';
    }

    final remainingDistance = progress?.remainingDistanceMeters ??
        route?.distanceMeters ??
        distanceMeters;
    final remainingDuration = route == null
        ? null
        : bikeEstimate == null
            ? (progress?.remainingDurationSeconds ?? route.durationSeconds)
            : null;
    final remainingTime = remainingDistance == null
        ? '--'
        : bikeEstimate == null
            ? (remainingDuration == null ? '--' : _duration(remainingDuration))
            : _bikeDurationForDistance(remainingDistance);
    final progressFraction = progress?.progressFraction.clamp(0.0, 1.0).toDouble() ?? 0.0;
    final speedValue = bikeEstimate == null
        ? target.travelMode.routeLabel
        : '${bikeEstimate!.preferences.averageSpeedKmh.toStringAsFixed(0)} km/h';
    final bikePaceSummary = bikeEstimate == null
        ? 'Definir velocidade e horas por dia'
        : 'Planejamento: ${bikeEstimate!.preferences.ridingHoursPerDay.toStringAsFixed(1)} h/dia · '
            '${bikeEstimate!.dayCount} dia(s) previstos';

    final water = _nearest(const <RouteExplorerCategory>{RouteExplorerCategory.water});
    final food = _nearest(const <RouteExplorerCategory>{
      RouteExplorerCategory.restaurant,
      RouteExplorerCategory.market,
    });
    final rest = _nearest(const <RouteExplorerCategory>{
      RouteExplorerCategory.camping,
      RouteExplorerCategory.stop,
      RouteExplorerCategory.viewpoint,
    });
    final stop = _nearest(const <RouteExplorerCategory>{
      RouteExplorerCategory.fuel,
      RouteExplorerCategory.health,
      RouteExplorerCategory.workshop,
    });

    final panelColor = warning
        ? scheme.secondaryContainer.withValues(alpha: 0.97)
        : scheme.surfaceContainerHighest.withValues(alpha: 0.97);
    final foreground = warning ? scheme.onSecondaryContainer : scheme.onSurface;
    final accent = warning ? scheme.secondary : scheme.primary;

    if (minimized) {
      // Modo padrão no pedal: manobra legível, destino e ações em ~2 linhas.
      // A gravação continua disponível, sem três botões empilhados.
      return Material(
        elevation: 8,
        color: Colors.transparent,
        borderRadius: BorderRadius.circular(18),
        clipBehavior: Clip.antiAlias,
        child: InkWell(
          onTap: docked ? onToggleMinimized : null,
          child: Container(
            decoration: BoxDecoration(
              color: panelColor,
              border: Border.all(color: accent.withValues(alpha: 0.22)),
            ),
            padding: const EdgeInsets.fromLTRB(9, 6, 7, 5),
            child: Column(mainAxisSize: MainAxisSize.min, children: [
              Row(children: [
                Container(
                  width: 38,
                  height: 38,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: accent.withValues(alpha: 0.13),
                    border: Border.all(color: accent.withValues(alpha: 0.5)),
                  ),
                  child: Icon(
                    !positionFresh ? Icons.gps_off_rounded
                        : _maneuverIcon(primaryInstruction),
                    color: accent,
                    size: 25,
                  ),
                ),
                const SizedBox(width: 8),
                Expanded(child: Text(
                  primaryInstruction,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                  style: TextStyle(
                    color: foreground, fontSize: 14, height: 1.06,
                    fontWeight: FontWeight.w800,
                  ),
                )),
                _navigationSmallButton(
                  tooltip: 'Expandir detalhes da navegação',
                  icon: Icons.keyboard_arrow_up_rounded,
                  onPressed: onToggleMinimized,
                ),
                _navigationSmallButton(
                  tooltip: 'Encerrar navegação',
                  icon: Icons.close_rounded,
                  onPressed: onStop,
                ),
              ]),
              Row(children: [
                const SizedBox(width: 3),
                Expanded(child: Text(
                  !positionFresh
                      ? '${target.label} · posição GPS indisponível'
                      : '${target.label} · ${_distance(remainingDistance)} · $remainingTime'
                          '${following ? '' : ' · mapa livre'}',
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: TextStyle(
                    color: foreground.withValues(alpha: 0.78),
                    fontSize: 10.5,
                    fontWeight: FontWeight.w700,
                  ),
                )),
                if (!following && onFollowRequested != null && positionFresh)
                  _navigationSmallButton(
                    tooltip: 'Voltar a seguir minha localização',
                    icon: Icons.my_location_rounded,
                    onPressed: onFollowRequested,
                  ),
                ?recordControl,
              ]),
            ]),
          ),
        ),
      );
    }

    // Painel detalhado de baixa altura, sem grandes vazios verticais.
    return Material(
      elevation: 10,
      color: Colors.transparent,
      borderRadius: BorderRadius.circular(20),
      clipBehavior: Clip.antiAlias,
      child: Container(
        padding: const EdgeInsets.fromLTRB(10, 5, 10, 7),
        decoration: BoxDecoration(
          color: panelColor,
          border: Border.all(color: accent.withValues(alpha: 0.25)),
        ),
        child: Column(mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch, children: [
          Row(children: [
            Icon(Icons.route_rounded, color: accent, size: 18),
            const SizedBox(width: 7),
            Expanded(child: Text('Navegação · ${target.label}',
              maxLines: 1, overflow: TextOverflow.ellipsis,
              style: TextStyle(color: foreground, fontSize: 12,
                fontWeight: FontWeight.w800))),
            ?recordControl,
            _navigationSmallButton(
              tooltip: following ? 'Seguindo posição' : 'Seguir minha localização',
              icon: Icons.my_location_rounded,
              onPressed: following ? null : onFollowRequested,
            ),
            _navigationSmallButton(
              tooltip: 'Minimizar navegação',
              icon: Icons.keyboard_arrow_down_rounded,
              onPressed: onToggleMinimized,
            ),
            _navigationSmallButton(
              tooltip: 'Encerrar navegação', icon: Icons.close_rounded,
              onPressed: onStop,
            ),
          ]),
          const SizedBox(height: 6),
          Row(children: [
            Container(
              width: 46, height: 46,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                color: accent.withValues(alpha: 0.15),
                border: Border.all(color: accent.withValues(alpha: 0.55)),
              ),
              child: Icon(!positionFresh ? Icons.gps_off_rounded :
                  networkOffline ? Icons.wifi_off_rounded :
                  progress?.offRoute == true ? Icons.alt_route_rounded :
                  _maneuverIcon(primaryInstruction),
                size: 27, color: accent),
            ),
            const SizedBox(width: 10),
            Expanded(child: Column(mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start, children: [
              Text(primaryInstruction, maxLines: 2,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(color: foreground, fontSize: 16,
                  height: 1.05, fontWeight: FontWeight.w900)),
              const SizedBox(height: 3),
              Text(secondaryInstruction, maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(color: foreground.withValues(alpha: 0.75),
                  fontSize: 11)),
            ])),
          ]),
          if (positionFresh && !following && onFollowRequested != null)
            Align(alignment: Alignment.centerLeft,
              child: TextButton.icon(
                onPressed: onFollowRequested,
                icon: const Icon(Icons.pan_tool_alt_rounded, size: 16),
                label: const Text('Mapa livre · tocar para seguir'),
              )),
          const SizedBox(height: 5),
          Row(children: [
            Expanded(child: MapNavigationMetricCell(
              icon: Icons.flag_rounded, value: _distance(remainingDistance),
              label: positionFresh ? 'restantes' : 'planejados', accent: accent,
              foreground: foreground, compact: true)),
            Expanded(child: MapNavigationMetricCell(
              icon: Icons.schedule_rounded, value: remainingTime,
              label: 'estimado', accent: accent,
              foreground: foreground, compact: true)),
            Expanded(child: MapNavigationMetricCell(
              icon: Icons.speed_rounded, value: speedValue,
              label: 'referência', accent: accent,
              foreground: foreground, compact: true)),
            Expanded(child: MapNavigationMetricCell(
              icon: Icons.route_rounded,
              value: positionFresh ? '${(progressFraction * 100).round()}%' : '--',
              label: 'concluído', accent: accent,
              foreground: foreground, compact: true)),
            if (routeAlternatives.length > 1)
              Expanded(child: MapRouteAlternativesButton(
                routes: routeAlternatives,
                selectedIndex: selectedRouteIndex,
                accent: accent,
                foreground: foreground,
                compact: true,
                distanceLabel: _distance,
                durationLabel: _routeDuration,
                deltaLabel: _routeDelta,
                onSelected: onRouteSelected,
              )),
          ]),
          if (target.travelMode == MapTravelMode.bicycle &&
              onEditBikePace != null)
            Row(children: [
              Expanded(child: Text(
                bikePaceSummary,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(fontSize: 11, color: foreground.withValues(alpha: 0.8)),
              )),
              TextButton.icon(
                onPressed: onEditBikePace,
                icon: const Icon(Icons.tune_rounded, size: 17),
                label: const Text('Ajustar ritmo'),
              ),
            ]),
          const SizedBox(height: 4),
          if (positionFresh) ClipRRect(borderRadius: BorderRadius.circular(6),
            child: LinearProgressIndicator(value: progressFraction, minHeight: 4,
              backgroundColor: foreground.withValues(alpha: 0.12),
              valueColor: AlwaysStoppedAnimation<Color>(accent))),
          if (water != null || food != null || rest != null || stop != null) ...[
            const SizedBox(height: 5),
            SizedBox(height: 56,
              child: ListView(scrollDirection: Axis.horizontal, children: [
                if (water != null) ...[
                  SizedBox(width: 100, child: MapNavigationPoiChip(
                    icon: Icons.water_drop_rounded, label: 'Água',
                    distance: _distance(water.distanceMeters),
                    foreground: foreground, accent: accent, compact: true)),
                  const SizedBox(width: 5),
                ],
                if (food != null) ...[
                  SizedBox(width: 100, child: MapNavigationPoiChip(
                    icon: Icons.restaurant_rounded, label: 'Comida',
                    distance: _distance(food.distanceMeters),
                    foreground: foreground, accent: accent, compact: true)),
                  const SizedBox(width: 5),
                ],
                if (rest != null) ...[
                  SizedBox(width: 100, child: MapNavigationPoiChip(
                    icon: Icons.chair_alt_rounded, label: 'Descanso',
                    distance: _distance(rest.distanceMeters),
                    foreground: foreground, accent: accent, compact: true)),
                  const SizedBox(width: 5),
                ],
                if (stop != null)
                  SizedBox(width: 100, child: MapNavigationPoiChip(
                    icon: Icons.local_gas_station_rounded, label: 'Parada',
                    distance: _distance(stop.distanceMeters),
                    foreground: foreground, accent: accent, compact: true)),
              ]),
            ),
          ],
          if (water != null || food != null || rest != null || stop != null ||
              bikeTripPlanLoading || bikeTripPlan != null)
          Row(children: [
            Expanded(child: Text('Pontos próximos por distância, não por estrada',
              maxLines: 2, style: TextStyle(fontSize: 9,
                color: foreground.withValues(alpha: 0.65)))),
            if (bikeTripPlanLoading)
              const SizedBox(width: 16, height: 16,
                child: CircularProgressIndicator(strokeWidth: 2))
            else if (bikeTripPlan != null && bikeTripPlan!.estimate.dayCount > 1)
              Tooltip(
                message: 'Ver plano por dias',
                child: TextButton.icon(
                  onPressed: onTripPlan,
                  icon: const Icon(Icons.calendar_month_rounded, size: 17),
                  label: Text('${bikeTripPlan!.estimate.dayCount} dias'),
                ),
              ),
          ]),
        ]),
      ),
    );
  }
}

class _RouteButtonBar extends StatelessWidget {
  const _RouteButtonBar({
    required this.recording,
    required this.paused,
    required this.hasRoute,
    required this.routeState,
    required this.distanceLabel,
    required this.onToggleRecording,
    required this.onTogglePause,
    required this.onExport,
  });

  final bool recording;
  final bool paused;
  final bool hasRoute;
  final MapRouteService routeState;
  final String distanceLabel;
  final VoidCallback? onToggleRecording;
  final VoidCallback? onTogglePause;
  final VoidCallback? onExport;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Material(
      elevation: 7,
      color: scheme.surface.withValues(alpha: 0.95),
      borderRadius: BorderRadius.circular(22),
      clipBehavior: Clip.antiAlias,
      child: recording
              ? Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 5, vertical: 3),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      IconButton(
                        tooltip: paused ? 'Continuar percurso' : 'Pausar percurso',
                        onPressed: onTogglePause,
                        visualDensity: VisualDensity.compact,
                        constraints: const BoxConstraints.tightFor(width: 34, height: 34),
                        icon: Icon(
                          paused ? Icons.play_arrow_rounded : Icons.pause_rounded,
                          size: 20,
                        ),
                      ),
                      Container(
                        width: 8,
                        height: 8,
                        decoration: BoxDecoration(
                          color: paused ? scheme.tertiary : scheme.error,
                          shape: BoxShape.circle,
                        ),
                      ),
                      const SizedBox(width: 6),
                      _LiveRouteElapsedPill(routeState: routeState),
                      const SizedBox(width: 8),
                      Text(
                        distanceLabel,
                        style: const TextStyle(fontSize: 12, fontWeight: FontWeight.w800),
                      ),
                      const SizedBox(width: 3),
                      TextButton.icon(
                        onPressed: onToggleRecording,
                        style: TextButton.styleFrom(
                          foregroundColor: scheme.error,
                          visualDensity: VisualDensity.compact,
                          padding: const EdgeInsets.symmetric(horizontal: 8),
                        ),
                        icon: const Icon(Icons.stop_rounded, size: 18),
                        label: const Text('Encerrar'),
                      ),
                    ],
                  ),
                )
              : Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    TextButton.icon(
                      onPressed: onToggleRecording,
                      style: TextButton.styleFrom(
                        visualDensity: VisualDensity.compact,
                        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 7),
                      ),
                      icon: Icon(Icons.fiber_manual_record_rounded, size: 16, color: scheme.error),
                      label: const Text('Gravar'),
                    ),
                    if (hasRoute)
                      IconButton(
                        tooltip: 'Exportar GPX',
                        onPressed: onExport,
                        visualDensity: VisualDensity.compact,
                        constraints: const BoxConstraints.tightFor(width: 34, height: 34),
                        icon: const Icon(Icons.file_upload_outlined, size: 19),
                      ),
                  ],
                ),
    );
  }
}
