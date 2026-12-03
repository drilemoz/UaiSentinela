part of 'map_monitoring_screen.dart';

extension _MapMonitoringTelemetrySupport on _MapMonitoringScreenState {
  String _gpsStatus(MapRoutePoint? current) {
    return switch (_routeState.availability) {
      null => 'Inicializando',
      LocationTrackingAvailability.ready => current == null
          ? 'Aguardando leitura'
          : MapTelemetryPolicy.isFresh(current)
              ? 'Ativo'
              : 'Leitura antiga',
      LocationTrackingAvailability.servicesDisabled => 'GPS desativado',
      LocationTrackingAvailability.permissionDenied => 'Permissão negada',
      LocationTrackingAvailability.permissionDeniedForever =>
        'Permissão bloqueada',
    };
  }

  Future<void> _showTelemetryPanel({
    required String title,
    required String subtitle,
    required IconData icon,
    required List<Listenable> listenables,
    required Widget Function(BuildContext context) contentBuilder,
  }) async {
    if (!mounted) return;

    Widget buildPanel(BuildContext panelContext) {
      final animation = Listenable.merge(<Listenable>[
        ...listenables,
        _telemetryPanelTick,
      ]);
      return AnimatedBuilder(
        animation: animation,
        builder: (context, _) {
          final scheme = Theme.of(context).colorScheme;
          return Material(
            color: scheme.surface,
            child: SafeArea(
              child: Column(
                children: [
                  Padding(
                    padding: const EdgeInsets.fromLTRB(18, 14, 10, 10),
                    child: MapTelemetryPanelHeader(
                      icon: icon,
                      title: title,
                      subtitle: subtitle,
                      trailing: IconButton(
                        tooltip: 'Fechar',
                        onPressed: () => Navigator.of(panelContext).pop(),
                        icon: const Icon(Icons.close_rounded),
                      ),
                    ),
                  ),
                  Divider(height: 1, color: scheme.outlineVariant),
                  Expanded(
                    child: SingleChildScrollView(
                      padding: const EdgeInsets.fromLTRB(18, 16, 18, 24),
                      child: contentBuilder(context),
                    ),
                  ),
                ],
              ),
            ),
          );
        },
      );
    }

    await showMapCenteredDialog<void>(
      context: context,
      maxWidth: 560,
      maxHeightFactor: 0.86,
      expand: true,
      barrierLabel: 'Fechar painel de $title',
      builder: buildPanel,
    );
  }

  String _formatReadingAge(Duration? age) {
    if (age == null) return '--';
    if (age.inSeconds < 2) return 'agora';
    if (age.inMinutes < 1) return '${age.inSeconds} s';
    if (age.inHours < 1) return '${age.inMinutes} min';
    return '${age.inHours} h';
  }

  Future<void> _showSpeedDetails() async {
    await _showTelemetryPanel(
      title: 'Velocidade',
      subtitle: 'Ritmo atual e estatísticas desta sessão',
      icon: Icons.speed_rounded,
      listenables: <Listenable>[_routeState, _bikeSensors],
      contentBuilder: (context) {
        final current = _routeState.current;
        final reading = _speedReading;
        final speed = reading?.kmh;
        final speedAccuracy = reading?.source == 'GPS'
            ? MapTelemetryPolicy.speedAccuracyKmh(MapTelemetryPolicy.freshPoint(current))
            : null;
        final average = _telemetrySession.averageSpeedKmh;
        final maximum = _telemetrySession.maximumSpeedKmh;
        final difference = speed == null || average == null ? null : speed - average;
        final comparison = difference == null
            ? 'Aguardando média suficiente para comparar o ritmo.'
            : difference.abs() < 0.5
                ? 'Ritmo atual próximo da média da sessão.'
                : difference > 0
                    ? '${difference.toStringAsFixed(1)} km/h acima da média da sessão.'
                    : '${difference.abs().toStringAsFixed(1)} km/h abaixo da média da sessão.';
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            MapSpeedDial(
              speedKmh: speed,
              averageKmh: average,
              maximumReferenceKmh: maximum,
            ),
            Text('Fonte atual: ${reading?.source ?? 'Sem leitura'} · '
                'média e máxima da sessão: GPS', textAlign: TextAlign.center),
            Text(
              comparison,
              textAlign: TextAlign.center,
              style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
            ),
            const SizedBox(height: 16),
            MapTelemetryMetricGrid(
              children: [
                MapTelemetryMetricTile(
                  label: 'Média da sessão',
                  value: average == null ? '--' : '${average.toStringAsFixed(1)} km/h',
                  icon: Icons.trending_flat_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Máxima da sessão',
                  value: maximum == null ? '--' : '${maximum.toStringAsFixed(1)} km/h',
                  icon: Icons.north_east_rounded,
                  emphasized: true,
                ),
                MapTelemetryMetricTile(
                  label: 'Distância gravada',
                  value: _formatDistance(),
                  icon: Icons.route_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Tempo de percurso',
                  value: _formatTripDuration(_routeState.elapsed),
                  icon: Icons.timer_outlined,
                ),
                MapTelemetryMetricTile(
                  label: 'Precisão da velocidade',
                  value: speedAccuracy == null
                      ? 'Não informada'
                      : '±${speedAccuracy.toStringAsFixed(1)} km/h',
                  icon: Icons.radar_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Amostras válidas',
                  value: '${_telemetrySession.speedSamples}',
                  detail: 'Somente leituras de velocidade fornecidas pelo GPS.',
                  icon: Icons.data_usage_rounded,
                ),
              ],
            ),
            const SizedBox(height: 12),
            Text(
              'Fonte atual: ${speed == null ? 'indisponível' : 'GPS do aparelho'}. O marcador fino no arco representa a média da sessão quando ela existe.',
              style: Theme.of(context).textTheme.bodySmall?.copyWith(
                    color: Theme.of(context).colorScheme.onSurfaceVariant,
                  ),
            ),
          ],
        );
      },
    );
  }

  Future<void> _showAltitudeDetails() async {
    await _showTelemetryPanel(
      title: 'Altitude',
      subtitle: 'Perfil recente e amplitude do percurso',
      icon: Icons.terrain_rounded,
      listenables: <Listenable>[_routeState],
      contentBuilder: (context) {
        final current = _routeState.current;
        final live = MapTelemetryPolicy.freshPoint(current);
        final summary = MapTelemetryPolicy.elevationSummary(
          _routeState.route,
          current: live,
        );
        final accuracy = MapTelemetryPolicy.validAccuracyMeters(
          live?.altitudeAccuracyMeters,
        );
        final liveAltitude = live?.altitudeMeters;
        final delta = summary.recentDeltaMeters;
        final trend = delta == null
            ? '--'
            : delta.abs() < 1
                ? 'Estável'
                : delta > 0
                    ? '+${delta.toStringAsFixed(1)} m'
                    : '${delta.toStringAsFixed(1)} m';
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            MapElevationProfileChart(valuesMeters: summary.recentProfileMeters),
            const SizedBox(height: 14),
            MapTelemetryMetricGrid(
              children: [
                MapTelemetryMetricTile(
                  label: 'Altitude atual',
                  value: liveAltitude == null
                      ? '--'
                      : '${liveAltitude.toStringAsFixed(1)} m',
                  detail: live == null ? 'Sem GPS recente; perfil histórico preservado.' : null,
                  icon: Icons.height_rounded,
                  emphasized: true,
                ),
                MapTelemetryMetricTile(
                  label: 'Tendência recente',
                  value: trend,
                  detail: 'Diferença entre a primeira e a última amostra do perfil.',
                  icon: delta != null && delta < 0
                      ? Icons.south_east_rounded
                      : Icons.north_east_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Mínima observada',
                  value: summary.minimumMeters == null
                      ? '--'
                      : '${summary.minimumMeters!.toStringAsFixed(1)} m',
                  icon: Icons.vertical_align_bottom_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Máxima observada',
                  value: summary.maximumMeters == null
                      ? '--'
                      : '${summary.maximumMeters!.toStringAsFixed(1)} m',
                  icon: Icons.vertical_align_top_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Amplitude',
                  value: summary.rangeMeters == null
                      ? '--'
                      : '${summary.rangeMeters!.toStringAsFixed(1)} m',
                  icon: Icons.swap_vert_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Precisão vertical',
                  value: accuracy == null
                      ? 'Não informada'
                      : '±${accuracy.toStringAsFixed(1)} m',
                  detail: '${summary.samples} leituras úteis no percurso.',
                  icon: Icons.radar_rounded,
                ),
              ],
            ),
            const SizedBox(height: 12),
            Text(
              'O perfil usa somente altitudes realmente fornecidas pelo GPS e descarta leituras com precisão vertical muito ruim. Não calcula ganho acumulado artificialmente a partir de ruído do sensor.',
              style: Theme.of(context).textTheme.bodySmall?.copyWith(
                    color: Theme.of(context).colorScheme.onSurfaceVariant,
                  ),
            ),
          ],
        );
      },
    );
  }

  IconData _weatherIcon(int? code) => switch (code) {
        0 || 1 => Icons.wb_sunny_rounded,
        2 => Icons.wb_cloudy_rounded,
        3 || 45 || 48 => Icons.cloud_rounded,
        51 || 53 || 55 || 56 || 57 => Icons.grain_rounded,
        61 || 63 || 65 || 66 || 67 || 80 || 81 || 82 =>
          Icons.water_drop_rounded,
        71 || 73 || 75 || 77 || 85 || 86 => Icons.ac_unit_rounded,
        95 || 96 || 99 => Icons.thunderstorm_rounded,
        _ => Icons.device_thermostat_rounded,
      };

  Future<void> _speakWeather() async {
    if (!_mapViewSettings.weatherVoiceEnabled) return;
    final message = MapWeatherPolicy.buildVoiceMessage(_weather.snapshot);
    if (message.isEmpty) return;
    await _mapVoice.deliver(message);
  }

  Future<void> _refreshWeatherManually() async {
    final current = MapTelemetryPolicy.freshPoint(_routeState.current);
    if (current == null) return;
    await _weather.refreshForLocation(
      latitude: current.latitude,
      longitude: current.longitude,
      force: true,
    );
  }

  Future<void> _showWeatherDetails() async {
    await _showTelemetryPanel(
      title: 'Clima',
      subtitle: 'Condição local e horizonte das próximas 12 horas',
      icon: _weatherIcon(_weather.snapshot.weatherCode?.value),
      listenables: <Listenable>[_weather, _routeState],
      contentBuilder: (context) {
        final snapshot = _weather.snapshot;
        final liveCondition = MapWeatherPolicy.currentValue(snapshot, snapshot.weatherCode);
        final liveTemperature = MapWeatherPolicy.currentValue(snapshot, snapshot.temperatureC);
        final liveFeels = MapWeatherPolicy.currentValue(snapshot, snapshot.apparentTemperatureC);
        final liveRain = MapWeatherPolicy.currentValue(snapshot, snapshot.precipitationProbabilityPercent);
        final liveWind = MapWeatherPolicy.currentValue(snapshot, snapshot.windSpeedKmh);
        final liveWindDirection = MapWeatherPolicy.currentValue(snapshot, snapshot.windDirectionDegrees);
        final liveHumidity = MapWeatherPolicy.currentValue(snapshot, snapshot.humidityPercent);
        final livePressure = MapWeatherPolicy.currentValue(snapshot, snapshot.surfacePressureHpa);
        final condition = MapWeatherPolicy.conditionLabel(liveCondition?.value);
        final assessment = MapWeatherPolicy.assessForRide(snapshot);
        final nextHour = snapshot.hourlyForecast.isEmpty ||
                MapWeatherPolicy.onlineOutdated(snapshot)
            ? null : snapshot.hourlyForecast.first;
        final current = _routeState.current;
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (_weather.loading) ...[
              const LinearProgressIndicator(),
              const SizedBox(height: 12),
            ],
            MapWeatherAssessmentBanner(assessment: assessment),
            Padding(
              padding: const EdgeInsets.only(top: 8, bottom: 8),
              child: Text(snapshot.latestObservedAt == null
                  ? 'Sem horário de observação informado.'
                  : 'Última observação há ${_formatReadingAge(DateTime.now().difference(snapshot.latestObservedAt!))}. '
                    'Dados guardados não representam necessariamente a condição atual.'),
            ),
            const SizedBox(height: 14),
            MapTelemetryMetricGrid(
              children: [
                MapTelemetryMetricTile(
                  label: 'Temperatura',
                  value: liveTemperature == null
                      ? '--'
                      : '${liveTemperature.value.toStringAsFixed(1)} °C',
                  detail: liveTemperature?.source.label ?? 'Leitura indisponível ou antiga',
                  icon: Icons.device_thermostat_rounded,
                  emphasized: true,
                ),
                MapTelemetryMetricTile(
                  label: 'Sensação',
                  value: liveFeels == null
                      ? '--'
                      : '${liveFeels.value.toStringAsFixed(1)} °C',
                  icon: Icons.thermostat_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Condição',
                  value: condition ?? '--',
                  icon: _weatherIcon(liveCondition?.value),
                ),
                MapTelemetryMetricTile(
                  label: 'Chuva · próximas horas',
                  value: liveRain == null
                      ? '--'
                      : '${liveRain.value.toStringAsFixed(0)}%',
                  icon: Icons.umbrella_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Vento',
                  value: liveWind == null
                      ? '--'
                      : '${liveWind.value.toStringAsFixed(1)} km/h',
                  detail: liveWindDirection == null
                      ? null
                      : MapWeatherPolicy.windDirectionLabel(
                          liveWindDirection.value,
                        ),
                  icon: Icons.air_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Umidade',
                  value: liveHumidity == null
                      ? '--'
                      : '${liveHumidity.value.toStringAsFixed(0)}%',
                  detail: liveHumidity?.source.label,
                  icon: Icons.water_drop_outlined,
                ),
                MapTelemetryMetricTile(
                  label: 'Pressão atmosférica',
                  value: livePressure == null
                      ? '--'
                      : '${livePressure.value.toStringAsFixed(1)} hPa',
                  detail: livePressure?.source.label,
                  icon: Icons.compress_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Radiação solar · previsão',
                  value: nextHour?.shortwaveRadiationWm2 == null
                      ? '--' : '${nextHour!.shortwaveRadiationWm2!.round()} W/m²',
                  detail: 'Estimativa meteorológica, não geração do painel solar',
                  icon: Icons.wb_sunny_outlined,
                ),
                MapTelemetryMetricTile(
                  label: 'Índice UV · previsão',
                  value: nextHour?.uvIndex == null
                      ? '--' : nextHour!.uvIndex!.toStringAsFixed(1),
                  detail: 'Previsão horária; não é medição local',
                  icon: Icons.sunny,
                ),
                MapTelemetryMetricTile(
                  label: 'Origem dos dados',
                  value: snapshot.origin.label,
                  detail: MapWeatherPolicy.onlineOutdated(snapshot)
                      ? 'Cache meteorológico antigo'
                      : MapWeatherService.providerLabel,
                  icon: Icons.hub_rounded,
                ),
              ],
            ),
            const SizedBox(height: 18),
            Text(
              MapWeatherPolicy.onlineOutdated(snapshot)
                  ? 'Previsão de 48 h · dados antigos'
                  : 'Previsão horária · até 48 h',
              style: Theme.of(context).textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w800,
                  ),
            ),
            const SizedBox(height: 8),
            MapWeatherForecastStrip(hours: snapshot.hourlyForecast),
            if (_weather.lastError != null) ...[
              const SizedBox(height: 12),
              Text(
                _weather.lastError!,
                style: TextStyle(color: Theme.of(context).colorScheme.error),
              ),
            ],
            const SizedBox(height: 14),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                FilledButton.tonalIcon(
                  onPressed: !MapTelemetryPolicy.isFresh(current) || _weather.loading
                      ? null
                      : () => unawaited(_refreshWeatherManually()),
                  icon: const Icon(Icons.refresh_rounded),
                  label: const Text('Atualizar'),
                ),
                if (_cyclingRoute?.points.isNotEmpty == true)
                  OutlinedButton.icon(
                    onPressed: _weather.loading
                        ? null : () => unawaited(_showWeatherAlongRoute()),
                    icon: const Icon(Icons.route_rounded),
                    label: const Text('Clima na rota'),
                  ),
                OutlinedButton.icon(
                  onPressed: !_mapViewSettings.weatherVoiceEnabled ||
                          MapWeatherPolicy.buildVoiceMessage(snapshot).isEmpty
                      ? null
                      : () => unawaited(_speakWeather()),
                  icon: const Icon(Icons.volume_up_rounded),
                  label: const Text('Ouvir resumo'),
                ),
              ],
            ),
            const SizedBox(height: 10),
            Text(
              'A avaliação para pedal usa limites locais transparentes de chuva, vento, rajadas, trovoadas e sensação térmica; ela não substitui avisos meteorológicos oficiais.',
              style: Theme.of(context).textTheme.bodySmall?.copyWith(
                    color: Theme.of(context).colorScheme.onSurfaceVariant,
                  ),
            ),
          ],
        );
      },
    );
  }

  Future<void> _showWeatherAlongRoute() async {
    final route = _cyclingRoute;
    if (route == null || route.points.length < 2) return;
    final future = _weather.forecastAlongRoute(
      points: route.points,
      estimatedTravelTime: Duration(seconds: route.durationSeconds.round()),
    );
    await showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Clima ao longo da rota'),
        content: SizedBox(
          width: 400,
          child: FutureBuilder(
            future: future,
            builder: (context, snapshot) {
              if (!snapshot.hasData && !snapshot.hasError) {
                return const Column(mainAxisSize: MainAxisSize.min, children: [
                  LinearProgressIndicator(),
                  SizedBox(height: 12),
                  Text('Consultando três pontos da rota…'),
                ]);
              }
              if (snapshot.hasError) {
                return const Text('Não foi possível obter a previsão da rota. Confira a internet.');
              }
              return SingleChildScrollView(
                child: Column(mainAxisSize: MainAxisSize.min, children: [
                  for (final item in snapshot.data!)
                    ListTile(
                      title: Text(item.label),
                      subtitle: Text(item.hour == null
                        ? 'Sem previsão válida para o horário estimado.'
                        : 'Chuva ${item.hour!.precipitationProbabilityPercent?.round() ?? '--'}% · '
                          'Vento ${item.hour!.windSpeedKmh?.round() ?? '--'} km/h · '
                          'Radiação ${item.hour!.shortwaveRadiationWm2?.round() ?? '--'} W/m² · '
                          'UV ${item.hour!.uvIndex?.toStringAsFixed(1) ?? '--'}'),
                      trailing: Text('${item.estimatedAt.toLocal().hour.toString().padLeft(2, '0')}h'),
                    ),
                  const Padding(
                    padding: EdgeInsets.only(top: 8),
                    child: Text('Previsões são estimativas dos horários de passagem e podem mudar. Não são medições do trajeto.'),
                  ),
                ]),
              );
            },
          ),
        ),
        actions: [TextButton(
          onPressed: () => Navigator.pop(dialogContext),
          child: const Text('Fechar'),
        )],
      ),
    );
  }

  Future<void> _showGpsDetails() async {
    await _showTelemetryPanel(
      title: 'GPS',
      subtitle: 'Qualidade, precisão e dados brutos da localização',
      icon: Icons.gps_fixed_rounded,
      listenables: <Listenable>[_routeState],
      contentBuilder: (context) {
        final current = _routeState.current;
        final live = MapTelemetryPolicy.freshPoint(current);
        final accuracy = MapTelemetryPolicy.validAccuracyMeters(
          current?.accuracyMeters,
        );
        final quality = MapTelemetryPolicy.gpsQuality(current);
        final speed = MapTelemetryPolicy.currentSpeedKmh(live);
        final speedAccuracy = MapTelemetryPolicy.speedAccuracyKmh(live);
        final heading = MapTelemetryPolicy.gpsHeadingDegrees(live);
        final headingAccuracy = MapTelemetryPolicy.validAccuracyMeters(
          live?.headingAccuracyDegrees,
        );
        final altitudeAccuracy = MapTelemetryPolicy.validAccuracyMeters(
          live?.altitudeAccuracyMeters,
        );
        final liveAltitude = live?.altitudeMeters;
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            MapGpsQualityIndicator(
              quality: quality,
              accuracyMeters: accuracy,
            ),
            if (current != null && live == null)
              Padding(
                padding: const EdgeInsets.only(top: 10),
                child: Text(
                  'Última posição histórica há ${_formatReadingAge(MapTelemetryPolicy.readingAge(current))}. '
                  'As coordenadas abaixo não são uma localização em tempo real.',
                ),
              ),
            const SizedBox(height: 14),
            MapTelemetryMetricGrid(
              children: [
                MapTelemetryMetricTile(
                  label: 'Status',
                  value: _gpsStatus(current),
                  icon: Icons.location_searching_rounded,
                  emphasized: true,
                ),
                MapTelemetryMetricTile(
                  label: 'Idade da leitura',
                  value: _formatReadingAge(
                    MapTelemetryPolicy.readingAge(current),
                  ),
                  icon: Icons.schedule_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Latitude',
                  value: current == null ? '--' : current.latitude.toStringAsFixed(6),
                  icon: Icons.my_location_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Longitude',
                  value: current == null ? '--' : current.longitude.toStringAsFixed(6),
                  icon: Icons.my_location_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Velocidade GPS',
                  value: speed == null ? '--' : '${speed.toStringAsFixed(1)} km/h',
                  detail: speedAccuracy == null
                      ? 'Precisão não informada'
                      : '±${speedAccuracy.toStringAsFixed(1)} km/h',
                  icon: Icons.speed_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Rumo do GPS (movimento)',
                  value: heading == null ? '--' : '${heading.toStringAsFixed(0)}°',
                  detail: headingAccuracy == null
                      ? null
                      : '±${headingAccuracy.toStringAsFixed(0)}°',
                  icon: Icons.explore_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Altitude',
                  value: liveAltitude == null
                      ? '--'
                      : '${liveAltitude.toStringAsFixed(1)} m',
                  detail: altitudeAccuracy == null
                      ? 'Precisão vertical não informada'
                      : '±${altitudeAccuracy.toStringAsFixed(1)} m',
                  icon: Icons.terrain_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Leituras rejeitadas',
                  value: '${_routeState.rejectedGpsPoints}',
                  detail: _routeState.lastGpsRejectionReason == null
                      ? 'Filtro sem rejeição recente registrada.'
                      : 'Último filtro: ${_routeState.lastGpsRejectionReason!.name}',
                  icon: Icons.filter_alt_rounded,
                ),
              ],
            ),
            const SizedBox(height: 12),
            Text(
              'Qualidade é uma classificação local baseada na precisão horizontal e na idade da leitura: excelente ≤5 m, boa ≤12 m, razoável ≤30 m; acima disso é marcada como fraca.',
              style: Theme.of(context).textTheme.bodySmall?.copyWith(
                    color: Theme.of(context).colorScheme.onSurfaceVariant,
                  ),
            ),
          ],
        );
      },
    );
  }

  Future<void> _showCompassDetails() async {
    await _showTelemetryPanel(
      title: 'Bússola',
      subtitle: 'Direção, fonte ativa e orientação do mapa',
      icon: Icons.explore_rounded,
      listenables: <Listenable>[
        _routeState,
        _mapViewSettings,
        _compassPanelTick,
      ],
      contentBuilder: (context) {
        final current = _routeState.current;
        final heading = _displayHeadingFor(current);
        final degrees = heading.headingDegrees;
        final sensor = _compassReading;
        final sensorAge = sensor == null
            ? null
            : DateTime.now().difference(sensor.recordedAt);
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            MapCompassDial(
              headingDegrees: degrees,
              directionLabel: _mapDirectionLabel(degrees),
            ),
            MapTelemetryMetricGrid(
              children: [
                MapTelemetryMetricTile(
                  label: 'Fonte em uso',
                  value: heading.source.label,
                  detail: heading.source == MapHeadingSource.sensor && sensor != null
                      ? sensor.sensor
                      : null,
                  icon: Icons.sensors_rounded,
                  emphasized: true,
                ),
                MapTelemetryMetricTile(
                  label: 'Direção',
                  value: degrees == null
                      ? '--'
                      : '${_mapDirectionLabel(degrees)} · ${degrees.toStringAsFixed(0)}°',
                  icon: Icons.navigation_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Sensor físico',
                  value: sensor == null ? 'Indisponível' : sensor.sensor,
                  detail: sensorAge == null
                      ? null
                      : 'Leitura há ${_formatReadingAge(sensorAge)}',
                  icon: Icons.phone_android_rounded,
                ),
                MapTelemetryMetricTile(
                  label: 'Modo do mapa',
                  value: _mapViewSettings.orientationMode.label,
                  icon: Icons.screen_rotation_rounded,
                ),
              ],
            ),
            const SizedBox(height: 16),
            Text(
              'Orientação do mapa',
              style: Theme.of(context).textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w800,
                  ),
            ),
            const SizedBox(height: 8),
            SegmentedButton<MapOrientationMode>(
              segments: const [
                ButtonSegment(
                  value: MapOrientationMode.northUp,
                  icon: Icon(Icons.north_rounded),
                  label: Text('Norte'),
                ),
                ButtonSegment(
                  value: MapOrientationMode.directionUp,
                  icon: Icon(Icons.explore_rounded),
                  label: Text('Direção'),
                ),
                ButtonSegment(
                  value: MapOrientationMode.routeUp,
                  icon: Icon(Icons.alt_route_rounded),
                  label: Text('Rota'),
                ),
              ],
              selected: <MapOrientationMode>{_mapViewSettings.orientationMode},
              onSelectionChanged: (selection) => unawaited(
                _setOrientationMode(
                  selection.first,
                  showUnavailableNotice: false,
                ),
              ),
            ),
            const SizedBox(height: 12),
            Text(
              'A direção exibida escolhe a melhor fonte real disponível entre sensor físico, GPS e geometria da rota. Nenhum rumo é fabricado quando as fontes estão ausentes.',
              style: Theme.of(context).textTheme.bodySmall?.copyWith(
                    color: Theme.of(context).colorScheme.onSurfaceVariant,
                  ),
            ),
          ],
        );
      },
    );
  }

  String _mapDirectionLabel(double? degrees) {
    if (degrees == null || !degrees.isFinite) return '--';
    const labels = ['N', 'NE', 'L', 'SE', 'S', 'SO', 'O', 'NO'];
    final normalized = MapViewPolicy.normalizeDegrees(degrees);
    return labels[((normalized + 22.5) ~/ 45) % 8];
  }
}
