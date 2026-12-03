part of 'trip_planning_screen.dart';

extension _TripStageNavigation on _TripPlanningScreenState {
  Widget _stageSlides(PlannedBikeTrip trip, List<BikeTripDayPlan> days,
      List<TripDayTerrain> terrain) {
    final selected = _selectedDayIndex.clamp(0, days.length - 1).toInt();
    final validChecks = days.where((day) => trip.stopChecks.any((check) =>
        check.matches(stage: day, selectedRouteIndex: trip.selectedIndex))).length;
    return Card(child: Padding(
      padding: const EdgeInsets.all(12),
      child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
        Row(mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [
          Text('Dia ${selected + 1} de ${days.length}',
              style: Theme.of(context).textTheme.titleMedium),
          Text('$validChecks/${days.length} conferidos',
              style: Theme.of(context).textTheme.bodySmall),
        ]),
        if (trip.startDate != null) Padding(
          padding: const EdgeInsets.only(top: 4),
          child: Text('Data prevista: ${_formatTripDate(trip.startDate!.add(Duration(days: selected)))}',
            style: Theme.of(context).textTheme.bodySmall),
        ),
        const SizedBox(height: 10),
        // Indicadores limitados para não criar dezenas de botões em roteiros
        // extensos; os botões Anterior/Próximo sempre alcançam todas as etapas.
        if (days.length <= 14)
          Row(children: [
            for (var i = 0; i < days.length; i++)
              Expanded(child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 2),
                child: Semantics(
                  button: true,
                  label: 'Mostrar dia ${i + 1} de ${days.length}',
                  selected: i == selected,
                  child: InkWell(
                    onTap: () => _switchStage(i, days.length),
                    borderRadius: BorderRadius.circular(7),
                    child: Container(
                      height: 25,
                      alignment: Alignment.center,
                      decoration: BoxDecoration(
                        color: i == selected
                            ? Theme.of(context).colorScheme.primary
                            : Theme.of(context).colorScheme.surfaceContainerHighest,
                        borderRadius: BorderRadius.circular(7),
                      ),
                      child: Text('${i + 1}', style: TextStyle(fontSize: 11,
                        color: i == selected
                            ? Theme.of(context).colorScheme.onPrimary
                            : Theme.of(context).colorScheme.onSurfaceVariant)),
                    ),
                  ),
                ),
              )),
          ]),
        const SizedBox(height: 8),
        GestureDetector(
          onHorizontalDragEnd: (details) {
            final velocity = details.primaryVelocity ?? 0;
            if (velocity.abs() < 180) return;
            _switchStage(selected + (velocity < 0 ? 1 : -1), days.length);
          },
          child: AnimatedSwitcher(
            duration: const Duration(milliseconds: 220),
            switchInCurve: Curves.easeOutCubic,
            transitionBuilder: (child, animation) => FadeTransition(
              opacity: animation,
              child: SlideTransition(
                position: Tween<Offset>(
                  begin: Offset(_slideForward ? 0.12 : -0.12, 0),
                  end: Offset.zero,
                ).animate(animation),
                child: child,
              ),
            ),
            child: KeyedSubtree(
              key: ValueKey('${trip.id}-${trip.selectedIndex}-${days[selected].day}'),
              child: _dayCard(days[selected], trip, terrain[selected]),
            ),
          ),
        ),
        const SizedBox(height: 10),
        Row(children: [
          Expanded(child: OutlinedButton.icon(
            onPressed: selected == 0 ? null : () => _switchStage(selected - 1, days.length),
            icon: const Icon(Icons.chevron_left_rounded),
            label: const Text('Anterior'),
          )),
          const SizedBox(width: 8),
          Expanded(child: FilledButton(
            onPressed: selected == days.length - 1
                ? null : () => _switchStage(selected + 1, days.length),
            child: const Row(mainAxisAlignment: MainAxisAlignment.center, children: [
              Flexible(child: Text('Próximo dia', maxLines: 1)),
              Icon(Icons.chevron_right_rounded),
            ]),
          )),
        ]),
        const SizedBox(height: 4),
        Text('Deslize o cartão para os lados para trocar de dia. '
            'As paradas sugeridas não confirmam água, acesso ou pernoite.',
            style: Theme.of(context).textTheme.bodySmall),
      ]),
    ));
  }
}
