part of 'trip_planning_screen.dart';

extension _TripDayWidgets on _TripPlanningScreenState {
  Widget _dayCard(BikeTripDayPlan day, PlannedBikeTrip trip, TripDayTerrain terrain) {
    final schedule = BikeTripSchedule.forDay(
      day: day,
      departureMinute: trip.departureMinute,
      breakEveryKm: trip.breakEveryKm,
      breakDurationMinutes: trip.breakMinutes,
      lunchDurationMinutes: trip.lunchMinutes,
      forceLunch: trip.forceLunch,
    );
    final savedCheck = _checkForDay(trip, day.day);
    final checkValid = savedCheck?.matches(
        stage: day, selectedRouteIndex: trip.selectedIndex) ?? false;
    final notices = TripDayReadinessService.notices(
      day: day, schedule: schedule,
      targetRidingHours: trip.ridingHoursPerDay,
      latestArrivalMinute: trip.latestArrivalMinute,
      terrain: terrain,
      minutesPer100Meters: trip.climbReserveMinutesPer100m,
      overnightManuallyChecked: checkValid && savedCheck?.overnightChecked == true,
      accessManuallyChecked: checkValid && savedCheck?.accessChecked == true,
    );
    final checkedItems = <String>[
      if (checkValid && savedCheck?.accessChecked == true) 'acesso',
      if (checkValid && savedCheck?.waterChecked == true) 'água',
      if (checkValid && savedCheck?.overnightChecked == true) 'pernoite',
    ];
    final climbReserve = TripEffortReserveService.reserveMinutes(
      terrain: terrain, minutesPer100Meters: trip.climbReserveMinutesPer100m,
    );
    final scheme = Theme.of(context).colorScheme;
    final statusColor = checkValid ? scheme.primary : scheme.error;
    return Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
      Row(children: [
        CircleAvatar(
          backgroundColor: scheme.primaryContainer,
          child: Text('${day.day}', style: TextStyle(
            color: scheme.onPrimaryContainer, fontWeight: FontWeight.bold)),
        ),
        const SizedBox(width: 10),
        Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Text(day.stopLabel, maxLines: 2, overflow: TextOverflow.ellipsis,
              style: Theme.of(context).textTheme.titleSmall),
          const SizedBox(height: 2),
          Text(savedCheck == null ? 'Parada não conferida'
              : checkValid ? 'Conferência manual salva offline'
              : 'Conferência antiga: revisar parada',
            style: TextStyle(fontSize: 12, color: statusColor)),
        ])),
        IconButton(
          tooltip: 'Ver parada do dia ${day.day} no mapa',
          icon: const Icon(Icons.map_outlined),
          onPressed: () => unawaited(_openMap(trip,
              focusPoint: LatLng(day.stopLatitude, day.stopLongitude))),
        ),
      ]),
      const SizedBox(height: 12),
      Row(children: [
        Expanded(child: _dayInfoMetric('Distância',
            '${(day.distanceMeters / 1000).toStringAsFixed(1)} km', Icons.route_rounded)),
        Expanded(child: _dayInfoMetric('Pedalando',
            '${(day.ridingDuration.inMinutes / 60).toStringAsFixed(1)} h', Icons.timer_outlined)),
      ]),
      const SizedBox(height: 12),
      Row(children: [
        Expanded(child: _dayInfoMetric('Saída',
            BikeTripDaySchedule.formatMinute(schedule.departureMinute), Icons.access_time_rounded)),
        Expanded(child: _dayInfoMetric('Chegada estimada',
            '~${BikeTripDaySchedule.formatMinute(schedule.arrivalMinute)}', Icons.flag_outlined)),
      ]),
      if (trip.dailyDistanceTargetKm != null &&
          (!trip.distanceGoalFirstDayOnly || day.day == 1))
        Padding(padding: const EdgeInsets.only(top: 8), child: Text(
          'Meta: ${trip.dailyDistanceTargetKm!.toStringAsFixed(1)} km · '
          'planejado: ${(day.distanceMeters / 1000).toStringAsFixed(1)} km. '
          'Confira o acesso e as paradas; a meta não garante pernoite.',
          style: Theme.of(context).textTheme.bodySmall,
        )),
      if (terrain.hasSamples) ...[
        const SizedBox(height: 12),
        Row(children: [
          const Icon(Icons.terrain_rounded, size: 18),
          const SizedBox(width: 7),
          Expanded(child: Text('Subida estimada: +${terrain.ascentMeters.toStringAsFixed(0)} m '
              '· descida: -${terrain.descentMeters.toStringAsFixed(0)} m',
              style: Theme.of(context).textTheme.bodySmall)),
        ]),
      ],
      if (notices.isNotEmpty) ...[
        const SizedBox(height: 9),
        Row(children: [
          Icon(Icons.warning_amber_rounded, color: scheme.error, size: 18),
          const SizedBox(width: 6),
          Expanded(child: Text('${notices.length} aviso(s) para revisar nos detalhes',
            style: TextStyle(color: scheme.error, fontSize: 12))),
        ]),
      ],
      const SizedBox(height: 10),
      Row(children: [
        Expanded(child: Text(checkValid
            ? (checkedItems.isEmpty
                ? 'Anotação salva; serviços não marcados.'
                : 'Conferido: ${checkedItems.join(' · ')}')
            : 'Acesso, água e pernoite não confirmados.',
            style: Theme.of(context).textTheme.bodySmall)),
        TextButton.icon(
          icon: const Icon(Icons.edit_outlined, size: 18),
          onPressed: () => unawaited(_editStopCheck(day, trip)),
          label: const Text('Conferir'),
        ),
      ]),
      ExpansionTile(
        key: ValueKey('details-${trip.id}-${trip.selectedIndex}-${day.day}'),
        tilePadding: EdgeInsets.zero,
        childrenPadding: const EdgeInsets.only(bottom: 6),
        title: const Text('Mais detalhes do dia'),
        children: [
          Align(alignment: Alignment.centerLeft,
            child: Text('${schedule.breakCount} pausa(s) (${schedule.breakMinutes} min); '
                'almoço ${schedule.lunchMinutes} min.')),
          if (climbReserve > 0)
            Align(alignment: Alignment.centerLeft,
              child: Text('Reserva de subida: +$climbReserve min '
                '(incluída no horário estimado).')),
          if (terrain.hasSamples)
            Align(alignment: Alignment.centerLeft,
              child: Text('Cobertura altimétrica: '
                  '${(terrain.coverageFraction * 100).toStringAsFixed(0)}% '
                  '(estimativa do provedor).'))
          else
            const Align(alignment: Alignment.centerLeft,
              child: Text('Perfil altimétrico indisponível; não foram inventados desníveis.')),
          for (final notice in notices)
            Padding(padding: const EdgeInsets.only(top: 6), child: Row(
              crossAxisAlignment: CrossAxisAlignment.start, children: [
                Icon(Icons.warning_amber_outlined, color: scheme.error, size: 17),
                const SizedBox(width: 6),
                Expanded(child: Text(notice, style: const TextStyle(fontSize: 12))),
              ],
            )),
          if (checkValid && savedCheck!.notes.isNotEmpty)
            Align(alignment: Alignment.centerLeft,
              child: Text('Nota offline: ${savedCheck.notes}',
                  style: Theme.of(context).textTheme.bodySmall)),
          if (savedCheck != null && !checkValid)
            const Text('Conferência antiga: parada alterada, revisar',
                style: TextStyle(fontSize: 12)),
          const SizedBox(height: 6),
          _weatherDayLine(day.day, trip),
          const SizedBox(height: 6),
          Align(alignment: Alignment.centerLeft,
            child: Text(day.usesKnownPlace
              ? 'Local candidato: ${day.stopKind}. Distância da via em linha reta: '
                  '${day.routeProximityMeters?.toStringAsFixed(0) ?? 'não medida'} m. '
                  'Verifique o acesso e a hospedagem.'
              : 'Parada aproximada: ${day.stopLatitude.toStringAsFixed(4)}, '
                  '${day.stopLongitude.toStringAsFixed(4)}. '
                  'Não indica cidade ou hospedagem confirmada.',
              style: Theme.of(context).textTheme.bodySmall)),
        ],
      ),
    ]);
  }

  Widget _dayInfoMetric(String label, String value, IconData icon) =>
      Row(children: [
        Icon(icon, size: 19, color: Theme.of(context).colorScheme.primary),
        const SizedBox(width: 7),
        Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(label, style: Theme.of(context).textTheme.labelSmall),
            Text(value, style: Theme.of(context).textTheme.titleMedium),
          ],
        )),
      ]);
}
