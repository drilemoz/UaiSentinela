part of 'map_monitoring_screen.dart';

class _CameraPipMenuButton extends StatelessWidget {
  const _CameraPipMenuButton({required this.onSelected});

  final ValueChanged<_CameraPipMenuAction> onSelected;

  @override
  Widget build(BuildContext context) => SizedBox(
        width: 30,
        height: 30,
        child: PopupMenuButton<_CameraPipMenuAction>(
          tooltip: 'Opções da câmera',
          onSelected: onSelected,
          padding: EdgeInsets.zero,
          child: DecoratedBox(
            decoration: BoxDecoration(
              color: Colors.black.withValues(alpha: 0.66),
              shape: BoxShape.circle,
            ),
            child: const Center(
              child: Icon(
                Icons.more_vert_rounded,
                size: 18,
                color: Colors.white,
              ),
            ),
          ),
          itemBuilder: (_) => const [
            PopupMenuItem(
              value: _CameraPipMenuAction.source,
              child: ListTile(
                dense: true,
                contentPadding: EdgeInsets.zero,
                leading: Icon(Icons.cameraswitch_outlined),
                title: Text('Trocar fonte'),
              ),
            ),
            PopupMenuItem(
              value: _CameraPipMenuAction.size,
              child: ListTile(
                dense: true,
                contentPadding: EdgeInsets.zero,
                leading: Icon(Icons.aspect_ratio_rounded),
                title: Text('Alterar tamanho'),
              ),
            ),
            PopupMenuItem(
              value: _CameraPipMenuAction.minimize,
              child: ListTile(
                dense: true,
                contentPadding: EdgeInsets.zero,
                leading: Icon(Icons.minimize_rounded),
                title: Text('Minimizar'),
              ),
            ),
            PopupMenuItem(
              value: _CameraPipMenuAction.hide,
              child: ListTile(
                dense: true,
                contentPadding: EdgeInsets.zero,
                leading: Icon(Icons.visibility_off_outlined),
                title: Text('Ocultar'),
              ),
            ),
          ],
        ),
      );
}

class _BikeRapidPressureAlertBanner extends StatelessWidget {
  const _BikeRapidPressureAlertBanner({
    required this.alert,
    required this.onTap,
  });

  final BikeRapidPressureLoss alert;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Semantics(
      button: true,
      label:
          '${alert.tire.label}. Perda rápida de pressão. ${alert.previousPsi.toStringAsFixed(0)} para ${alert.currentPsi.toStringAsFixed(0)} PSI.',
      child: Material(
        elevation: 8,
        color: scheme.errorContainer.withValues(alpha: 0.98),
        borderRadius: BorderRadius.circular(alert.prominent ? 18 : 28),
        clipBehavior: Clip.antiAlias,
        child: InkWell(
          onTap: onTap,
          child: Padding(
            padding: alert.prominent
                ? const EdgeInsets.symmetric(horizontal: 14, vertical: 12)
                : const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Icon(
                  Icons.warning_amber_rounded,
                  color: scheme.onErrorContainer,
                  size: alert.prominent ? 28 : 20,
                ),
                const SizedBox(width: 10),
                Flexible(
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        '${alert.tire.label.toUpperCase()} · PERDA RÁPIDA',
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: TextStyle(
                          color: scheme.onErrorContainer,
                          fontWeight: FontWeight.w900,
                          fontSize: alert.prominent ? 14 : 12,
                        ),
                      ),
                      Text(
                        '${alert.previousPsi.toStringAsFixed(0)} → ${alert.currentPsi.toStringAsFixed(0)} PSI'
                        '${alert.prominent ? ' · Reduza e pare em segurança.' : ''}',
                        maxLines: alert.prominent ? 2 : 1,
                        overflow: TextOverflow.ellipsis,
                        style: TextStyle(
                          color: scheme.onErrorContainer,
                          fontWeight: FontWeight.w700,
                          fontSize: alert.prominent ? 13 : 11,
                        ),
                      ),
                    ],
                  ),
                ),
                const SizedBox(width: 8),
                Icon(
                  Icons.chevron_right_rounded,
                  color: scheme.onErrorContainer,
                  size: 20,
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _BikeMapPanel extends StatelessWidget {
  const _BikeMapPanel({
    required this.sensors,
    required this.safety,
  });

  final BikeSensorService sensors;
  final BikePressureSafetyService safety;

  @override
  Widget build(BuildContext context) => ListenableBuilder(
        listenable: safety,
        builder: (context, _) => ListenableBuilder(
          listenable: sensors,
          builder: (context, _) {
            final snapshot = sensors.snapshot;
            final frontRapid =
                safety.activeRapidLosses[BikeTirePosition.front];
            final rearRapid = safety.activeRapidLosses[BikeTirePosition.rear];
            return SingleChildScrollView(
              padding: const EdgeInsets.fromLTRB(16, 8, 16, 22),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                mainAxisSize: MainAxisSize.min,
                children: [
                  Row(
                    children: [
                      const Icon(Icons.pedal_bike_rounded, size: 26),
                      const SizedBox(width: 10),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            const Text(
                              'Bike · pneus e ESP32',
                              style: TextStyle(
                                fontSize: 18,
                                fontWeight: FontWeight.w900,
                              ),
                            ),
                            Text(
                              snapshot?.simulated == true
                                  ? 'SIMULAÇÃO · mesma fonte de dados do Monitoramento'
                                  : snapshot?.connected == true
                                      ? 'ESP32 conectado · telemetria compartilhada'
                                      : 'ESP32 desconectado ou sem dados',
                              style: Theme.of(context).textTheme.bodySmall,
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 14),
                  _BikeTireCard(
                    title: 'PNEU DIANTEIRO',
                    psi: snapshot?.frontTirePsi,
                    available: snapshot?.frontTirePressureAvailable == true,
                    connected: snapshot?.connected == true,
                    minimumPsi: snapshot?.effectiveFrontMinimumPsi ?? 30,
                    criticalPsi: snapshot?.frontCriticalTirePressurePsi ?? 24,
                    rapidLoss: frontRapid,
                  ),
                  const SizedBox(height: 10),
                  _BikeTireCard(
                    title: 'PNEU TRASEIRO',
                    psi: snapshot?.rearTirePsi,
                    available: snapshot?.rearTirePressureAvailable == true,
                    connected: snapshot?.connected == true,
                    minimumPsi: snapshot?.effectiveRearMinimumPsi ?? 30,
                    criticalPsi: snapshot?.rearCriticalTirePressurePsi ?? 24,
                    rapidLoss: rearRapid,
                  ),
                  const SizedBox(height: 12),
                  _BikeSensorMetaCard(snapshot: snapshot),
                  if (frontRapid != null || rearRapid != null) ...[
                    const SizedBox(height: 10),
                    const Text(
                      'Perda rápida é calculada pela variação temporal e confirmada por leituras subsequentes. Ela é diferente do alerta de pressão baixa.',
                      style: TextStyle(fontSize: 12, fontWeight: FontWeight.w600),
                    ),
                  ],
                ],
              ),
            );
          },
        ),
      );
}

class _BikeTireCard extends StatelessWidget {
  const _BikeTireCard({
    required this.title,
    required this.psi,
    required this.available,
    required this.connected,
    required this.minimumPsi,
    required this.criticalPsi,
    required this.rapidLoss,
  });

  final String title;
  final double? psi;
  final bool available;
  final bool connected;
  final double minimumPsi;
  final double criticalPsi;
  final BikeRapidPressureLoss? rapidLoss;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final value = psi ?? 0;
    final (label, color, icon) = rapidLoss != null
        ? ('PERDA RÁPIDA', scheme.error, Icons.trending_down_rounded)
        : !connected || !available
            ? ('SEM DADOS', scheme.outline, Icons.link_off_rounded)
            : value <= criticalPsi
                ? ('CRÍTICA', scheme.error, Icons.error_rounded)
                : value < minimumPsi
                    ? ('PRESSÃO BAIXA', Colors.orange.shade800,
                        Icons.warning_amber_rounded)
                    : ('NORMAL', Colors.green.shade700,
                        Icons.check_circle_rounded);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: color.withValues(alpha: 0.09),
        borderRadius: BorderRadius.circular(18),
        border: Border.all(color: color.withValues(alpha: 0.36)),
      ),
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Row(
          children: [
            Icon(icon, color: color, size: 28),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(title,
                      style: const TextStyle(fontWeight: FontWeight.w900)),
                  Text(
                    label,
                    style: TextStyle(
                      color: color,
                      fontSize: 12,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  if (rapidLoss != null)
                    Text(
                      '${rapidLoss!.previousPsi.toStringAsFixed(0)} → ${rapidLoss!.currentPsi.toStringAsFixed(0)} PSI · queda ${rapidLoss!.dropPsi.toStringAsFixed(1)} PSI',
                      style: Theme.of(context).textTheme.bodySmall,
                    ),
                ],
              ),
            ),
            const SizedBox(width: 8),
            Column(
              crossAxisAlignment: CrossAxisAlignment.end,
              children: [
                Text(
                  connected && available ? value.toStringAsFixed(1) : '--',
                  style: const TextStyle(
                    fontSize: 24,
                    fontWeight: FontWeight.w900,
                    height: 1,
                  ),
                ),
                const Text('PSI', style: TextStyle(fontSize: 11)),
                Text(
                  'limite ${minimumPsi.toStringAsFixed(0)}',
                  style: Theme.of(context).textTheme.labelSmall,
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _BikeSensorMetaCard extends StatelessWidget {
  const _BikeSensorMetaCard({required this.snapshot});

  final BikeSensorSnapshot? snapshot;

  @override
  Widget build(BuildContext context) {
    final item = snapshot;
    final captured = item?.capturedAt;
    final time = captured == null
        ? '--'
        : '${captured.hour.toString().padLeft(2, '0')}:'
            '${captured.minute.toString().padLeft(2, '0')}:'
            '${captured.second.toString().padLeft(2, '0')}';
    final module = item?.simulated == true
        ? 'Emulador ESP32'
        : (item?.moduleId?.trim().isNotEmpty == true
            ? item!.moduleId!
            : 'Não identificado');
    return Card(
      margin: EdgeInsets.zero,
      child: Padding(
        padding: const EdgeInsets.all(13),
        child: Wrap(
          spacing: 18,
          runSpacing: 10,
          children: [
            _BikeMetaItem(
              icon: item?.connected == true
                  ? Icons.link_rounded
                  : Icons.link_off_rounded,
              label: 'Conexão',
              value: item?.connected == true ? 'Conectado' : 'Sem dados',
            ),
            _BikeMetaItem(
              icon: Icons.memory_rounded,
              label: 'Módulo',
              value: module,
            ),
            _BikeMetaItem(
              icon: Icons.schedule_rounded,
              label: 'Atualização',
              value: time,
            ),
            if (item?.batteryAvailable == true)
              _BikeMetaItem(
                icon: Icons.battery_5_bar_rounded,
                label: 'Bateria sensores',
                value: '${item!.sensorBatteryPercent}%',
              ),
            if (item?.temperatureAvailable == true &&
                item?.ambientTemperatureC != null)
              _BikeMetaItem(
                icon: Icons.thermostat_rounded,
                label: 'Temperatura',
                value: '${item!.ambientTemperatureC!.toStringAsFixed(1)} °C',
              ),
          ],
        ),
      ),
    );
  }
}

class _BikeMetaItem extends StatelessWidget {
  const _BikeMetaItem({
    required this.icon,
    required this.label,
    required this.value,
  });

  final IconData icon;
  final String label;
  final String value;

  @override
  Widget build(BuildContext context) => SizedBox(
        width: 142,
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(icon, size: 18),
            const SizedBox(width: 7),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(label, style: Theme.of(context).textTheme.labelSmall),
                  Text(
                    value,
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(fontWeight: FontWeight.w800),
                  ),
                ],
              ),
            ),
          ],
        ),
      );
}

