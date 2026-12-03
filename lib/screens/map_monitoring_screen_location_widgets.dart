part of 'map_monitoring_screen.dart';

extension _MapLocationWidgets on _MapMonitoringScreenState {
  Marker _pinMarker(
    MapRoutePoint point,
    IconData icon,
    Color color,
    String semanticLabel,
  ) {
    return Marker(
      point: LatLng(point.latitude, point.longitude),
      width: 42,
      rotate: true,
      height: 42,
      child: Semantics(
        label: semanticLabel,
        child: Icon(icon, size: 34, color: color),
      ),
    );
  }

  Widget _buildUnavailable(BuildContext context) {
    final availability = _routeState.availability;
    final forever =
        availability == LocationTrackingAvailability.permissionDeniedForever;
    final disabled =
        availability == LocationTrackingAvailability.servicesDisabled;
    final title = disabled
        ? 'Localização do aparelho está desligada'
        : forever
            ? 'Permissão de localização bloqueada'
            : 'Permissão de localização necessária';
    final body = disabled
        ? 'Ative a localização do Android para mostrar sua posição e registrar o trajeto.'
        : forever
            ? 'Abra as configurações do Uai Sentinela e permita localização durante o uso.'
            : 'O GPS alimenta a mesma sessão de percurso do Monitor e do mapa completo; uma gravação ativa continua ao trocar de tela.';
    final scheme = Theme.of(context).colorScheme;
    final safePadding = MediaQuery.paddingOf(context);

    return Scaffold(
      extendBody: true,
      body: Stack(
        fit: StackFit.expand,
        children: [
          DecoratedBox(
            decoration: BoxDecoration(
              gradient: LinearGradient(
                begin: Alignment.topCenter,
                end: Alignment.bottomCenter,
                colors: [
                  scheme.surfaceContainerHighest,
                  scheme.surface,
                ],
              ),
            ),
          ),
          Center(
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 520),
              child: Padding(
                padding: const EdgeInsets.fromLTRB(24, 88, 24, 72),
                child: Material(
                  elevation: 4,
                  color: scheme.surface.withValues(alpha: 0.96),
                  borderRadius: BorderRadius.circular(24),
                  child: Padding(
                    padding: const EdgeInsets.all(24),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Icon(
                          Icons.location_off_outlined,
                          size: 56,
                          color: scheme.primary,
                        ),
                        const SizedBox(height: 16),
                        Text(
                          title,
                          style: Theme.of(context).textTheme.titleLarge,
                          textAlign: TextAlign.center,
                        ),
                        const SizedBox(height: 8),
                        Text(body, textAlign: TextAlign.center),
                        const SizedBox(height: 20),
                        FilledButton.icon(
                          onPressed: () async {
                            if (disabled) {
                              await _location.openLocationSettings();
                            } else if (forever) {
                              await _location.openAppSettings();
                            } else {
                              await _initialize();
                            }
                          },
                          icon: Icon(
                            disabled
                                ? Icons.location_searching_rounded
                                : Icons.settings_outlined,
                          ),
                          label: Text(
                            disabled
                                ? 'Ativar localização'
                                : forever
                                    ? 'Abrir configurações'
                                    : 'Permitir localização',
                          ),
                        ),
                        if (disabled || forever) ...[
                          const SizedBox(height: 8),
                          TextButton(
                            onPressed: _initialize,
                            child: const Text('Verificar novamente'),
                          ),
                        ],
                      ],
                    ),
                  ),
                ),
              ),
            ),
          ),
          Positioned(
            top: safePadding.top + 8,
            left: 8,
            child: _MapControlButton(
              tooltip: 'Voltar',
              icon: Icons.arrow_back_rounded,
              onPressed: () => Navigator.of(context).maybePop(),
            ),
          ),
          Positioned(
            top: safePadding.top + 8,
            right: 8,
            child: _MapControlButton(
              tooltip: 'Mapas offline',
              icon: Icons.download_for_offline_outlined,
              onPressed: () => unawaited(_openOfflineMaps()),
            ),
          ),
        ],
      ),
    );
  }
}
