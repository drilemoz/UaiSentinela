part of 'trip_planning_screen.dart';

extension _TripOfflineWidgets on _TripPlanningScreenState {
  Widget _offlineReadinessCard(PlannedBikeTrip trip, BikeTripPlan plan) {
    // O diagnóstico é sob demanda e somente vale para a mesma instância
    // imutável da viagem. Editou o plano? Deve repetir a conferência.
    final report = identical(_lastReadinessTrip, trip)
        ? _lastReadinessReport : null;
    return Card(child: Padding(
      padding: const EdgeInsets.all(12),
      child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
        const Text('Preparação offline antes de sair',
            style: TextStyle(fontWeight: FontWeight.bold)),
        const SizedBox(height: 5),
        const Text('Confira sem internet e sem GPS se existem mapas locais, '
            'quais trechos estão dentro dos limites declarados dos MBTiles, '
            'pontos de apoio salvos e paradas conferidas. A análise não faz '
            'download nem verifica cada tile do mapa.',
            style: TextStyle(fontSize: 12)),
        const SizedBox(height: 8),
        OutlinedButton.icon(
          onPressed: _checkingOfflineReadiness
              ? null : () => unawaited(_checkOfflineReadiness(trip, plan)),
          icon: const Icon(Icons.fact_check_outlined),
          label: Text(_checkingOfflineReadiness
              ? 'Conferindo arquivos locais…' : 'Verificar preparação offline'),
        ),
        if (_checkingOfflineReadiness) const LinearProgressIndicator(),
        if (report != null) ...[
          const SizedBox(height: 8),
          Text(report.needsReview
              ? 'Há itens a revisar antes da viagem.'
              : 'Nenhuma pendência básica encontrada; teste os mapas e paradas na prática.',
              style: const TextStyle(fontWeight: FontWeight.w600)),
          const SizedBox(height: 6),
          Text('MBTiles presentes: ${report.availableMaps} '
              '· ausentes/inacessíveis: ${report.missingMapFiles}'),
          Text('Amostras da rota nos limites declarados: '
              '${report.samplesWithinMapBounds}/${report.routeSamples} '
              '· desconhecidas: ${report.samplesWithUnknownCoverage} '
              '· fora dos limites: ${report.samplesOutsideAvailableBounds}'),
          Text('Pacotes de pontos: ${report.offlinePoiPackages} '
              '· apoios próximos identificados: ${report.offlinePoisNearRoute} '
              '· localidades guardadas na viagem: ${report.savedItineraryPlaces}'),
          Text('Etapas com conferência manual válida: '
              '${report.stagesWithManualChecks}/${report.stages} '
              '· pernoites intermediários pendentes: '
              '${report.intermediateStopsWithoutOvernightCheck}'),
          if (report.warnings.isNotEmpty) ...[
            const SizedBox(height: 6),
            for (final warning in report.warnings)
              Padding(
                padding: const EdgeInsets.only(bottom: 5),
                child: Row(crossAxisAlignment: CrossAxisAlignment.start, children: [
                  const Icon(Icons.warning_amber_outlined, size: 17),
                  const SizedBox(width: 6),
                  Expanded(child: Text(warning, style: const TextStyle(fontSize: 12))),
                ]),
              ),
          ],
          const SizedBox(height: 5),
          Text('Verificado ${report.checkedAt.toLocal().day}/'
              '${report.checkedAt.toLocal().month} às '
              '${report.checkedAt.toLocal().hour.toString().padLeft(2, '0')}:'
              '${report.checkedAt.toLocal().minute.toString().padLeft(2, '0')}. '
              'Amostragem e retângulos geográficos não garantem tiles em todos '
              'os zooms, acesso por estrada, água ou hospedagem. '
              'Repetir após modificar a viagem ou os mapas.',
              style: Theme.of(context).textTheme.bodySmall),
        ],
      ]),
    ));
  }
}
