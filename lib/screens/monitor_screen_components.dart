part of 'monitor_screen.dart';

class _CameraPaneLabel extends StatelessWidget {
  const _CameraPaneLabel({
    required this.title,
    required this.active,
    this.detail,
  });

  final String title;
  final String? detail;
  final bool active;

  @override
  Widget build(BuildContext context) {
    final secondary = detail?.trim();
    return Container(
      constraints: const BoxConstraints(maxWidth: 160),
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 5),
      decoration: BoxDecoration(
        color: Colors.black.withValues(alpha: 0.72),
        borderRadius: BorderRadius.circular(9),
        border: Border.all(color: Colors.white.withValues(alpha: 0.12)),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: 7,
            height: 7,
            decoration: BoxDecoration(
              color: active ? const Color(0xFF69D59C) : const Color(0xFFFFB4AB),
              shape: BoxShape.circle,
            ),
          ),
          const SizedBox(width: 6),
          Flexible(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  title,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(
                    fontSize: 10.5,
                    fontWeight: FontWeight.w900,
                    color: Colors.white,
                  ),
                ),
                if (secondary != null && secondary.isNotEmpty) ...[
                  const SizedBox(height: 1),
                  Text(
                    secondary,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: TextStyle(
                      fontSize: 8.5,
                      color: Colors.white.withValues(alpha: 0.70),
                    ),
                  ),
                ],
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _CompactMonitorTopHud extends StatelessWidget {
  const _CompactMonitorTopHud({
    required this.sourceStatus,
    this.deviceModel,
    required this.detectionCount,
    required this.bikeSnapshot,
    required this.approach,
    required this.deviceStrip,
    required this.fillPreview,
    required this.fullscreen,
    required this.fullscreenChanging,
    required this.voiceEnabled,
    required this.aiEnabled,
    required this.detectionDelayed,
    required this.processing,
    required this.onClose,
    required this.onFullscreen,
    required this.onToggleFill,
    required this.onToggleVoice,
    required this.menu,
  });

  final VideoSourceStatus sourceStatus;
  final String? deviceModel;
  final int detectionCount;
  final BikeSensorSnapshot? bikeSnapshot;
  final BikeApproachStatus approach;
  final Widget deviceStrip;
  final bool fillPreview;
  final bool fullscreen;
  final bool fullscreenChanging;
  final bool voiceEnabled;
  final bool aiEnabled;
  final bool detectionDelayed;
  final bool processing;
  final VoidCallback onClose;
  final VoidCallback? onFullscreen;
  final VoidCallback onToggleFill;
  final VoidCallback onToggleVoice;
  final Widget menu;

  @override
  Widget build(BuildContext context) {
    final streaming = sourceStatus.state == VideoSourceState.streaming;
    final detectedModel = deviceModel?.trim() ?? '';
    final title = detectedModel.isNotEmpty && streaming
        ? '$detectedModel · Ao vivo'
        : (sourceStatus.message ?? (streaming ? 'Ao vivo' : 'Monitor'));
    return LayoutBuilder(
      builder: (context, constraints) {
        final compact = constraints.maxWidth < 520;
        return Material(
          textStyle: const TextStyle(color: Colors.white),
          color: Colors.black.withValues(alpha: 0.78),
          borderRadius: BorderRadius.circular(18),
          clipBehavior: Clip.antiAlias,
          child: Padding(
            padding: const EdgeInsets.fromLTRB(8, 6, 8, 8),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Row(
                  children: [
                    IconButton(
                      tooltip: 'Sair do monitoramento',
                      onPressed: onClose,
                      icon: const Icon(Icons.arrow_back_rounded),
                      visualDensity: VisualDensity.compact,
                    ),
                    _StatusDot(active: streaming),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        title,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: const TextStyle(fontWeight: FontWeight.w900),
                      ),
                    ),
                    if (compact)
                      IconButton(
                        tooltip: 'Encerrar monitoramento',
                        onPressed: onClose,
                        icon: const Icon(Icons.stop_circle_outlined),
                        visualDensity: VisualDensity.compact,
                      )
                    else
                      TextButton.icon(
                        onPressed: onClose,
                        icon: const Icon(Icons.stop_circle_outlined, size: 18),
                        label: const Text('Encerrar'),
                      ),
                    if (!fullscreen)
                      IconButton(
                        tooltip: 'Tela inteira',
                        onPressed: fullscreenChanging ? null : onFullscreen,
                        icon: const Icon(Icons.fullscreen_rounded),
                        visualDensity: VisualDensity.compact,
                      )
                    else
                      IconButton(
                        tooltip: 'Sair da tela inteira',
                        onPressed: fullscreenChanging ? null : onFullscreen,
                        icon: const Icon(Icons.fullscreen_exit_rounded),
                        visualDensity: VisualDensity.compact,
                      ),
                    IconButton(
                      tooltip: voiceEnabled ? 'Desativar voz' : 'Ativar voz',
                      onPressed: onToggleVoice,
                      icon: Icon(
                        voiceEnabled
                            ? Icons.volume_up_rounded
                            : Icons.volume_off_rounded,
                      ),
                      visualDensity: VisualDensity.compact,
                    ),
                    menu,
                  ],
                ),
                Align(
                  alignment: Alignment.centerLeft,
                  child: Wrap(
                    spacing: 7,
                    runSpacing: 7,
                    children: [
                      _HudPill(
                        icon: streaming
                            ? Icons.fiber_manual_record_rounded
                            : Icons.videocam_off_outlined,
                        label: title,
                        active: streaming,
                      ),
                      _HudPill(
                        icon: aiEnabled
                            ? Icons.psychology_alt_outlined
                            : Icons.psychology_outlined,
                        label: !aiEnabled
                            ? 'IA desligada'
                            : detectionDelayed
                            ? 'IA atrasada'
                            : processing
                            ? 'IA analisando'
                            : 'IA ativa',
                        active: aiEnabled,
                      ),
                      _HudPill(
                        icon: Icons.radar_rounded,
                        label: 'Detectados $detectionCount',
                        active: detectionCount > 0,
                      ),
                      _HudPill(
                        icon: fillPreview
                            ? Icons.fullscreen_rounded
                            : Icons.fit_screen_rounded,
                        label: fillPreview ? 'Preencher' : 'Ajustar',
                        active: fillPreview,
                        onTap: onToggleFill,
                      ),
                    ],
                  ),
                ),
                if (bikeSnapshot != null) ...[
                  const SizedBox(height: 6),
                  BikeRideHud(snapshot: bikeSnapshot!),
                ],
                if (approach.visible) ...[
                  const SizedBox(height: 6),
                  BikeApproachBanner(status: approach),
                ],
                const SizedBox(height: 6),
                deviceStrip,
              ],
            ),
          ),
        );
      },
    );
  }
}

class _DeviceStatusStrip extends StatelessWidget {
  const _DeviceStatusStrip({
    required this.localDevice,
    required this.remoteStatus,
    required this.sourceType,
    required this.sourceStatus,
    required this.receiverActive,
    required this.networkLatencyMs,
    required this.onTap,
    this.secondarySourceType,
    this.secondarySourceStatus,
    this.secondaryRemoteStatus,
    this.secondaryLabel,
    this.primaryLabel,
    this.embedded = false,
    this.aiEnabled = true,
    this.onModelTap,
    this.onDiagnosticTap,
  });

  final DeviceTelemetrySnapshot? localDevice;
  final RemotePhoneStatus? remoteStatus;
  final VideoSourceType sourceType;
  final VideoSourceStatus sourceStatus;
  final bool receiverActive;
  final int? networkLatencyMs;
  final VoidCallback onTap;
  final VideoSourceType? secondarySourceType;
  final VideoSourceStatus? secondarySourceStatus;
  final RemotePhoneStatus? secondaryRemoteStatus;
  final String? secondaryLabel;
  final String? primaryLabel;
  final bool embedded;
  final bool aiEnabled;
  final VoidCallback? onModelTap;
  final VoidCallback? onDiagnosticTap;

  @override
  Widget build(BuildContext context) {
    final remoteSource =
        sourceType == VideoSourceType.remotePhone ||
        sourceType == VideoSourceType.esp32;
    final transmitterTelemetry = remoteSource
        ? remoteStatus?.device
        : localDevice;
    final transmitterOnline = remoteSource
        ? sourceStatus.state == VideoSourceState.streaming &&
              remoteStatus?.online != false &&
              remoteStatus?.isStale() != true
        : sourceStatus.state == VideoSourceState.streaming;
    final transmitterLabel = switch (sourceType) {
      VideoSourceType.remotePhone =>
        (remoteStatus?.device?.deviceModel?.trim().isNotEmpty == true)
            ? remoteStatus!.device!.deviceModel!.trim()
            : 'Transmissor',
      VideoSourceType.localCamera => 'Local',
      VideoSourceType.rtsp => 'Câmera RTSP',
      VideoSourceType.esp32 => 'ESP32',
    };
    final latency = remoteSource && networkLatencyMs != null
        ? '$networkLatencyMs ms'
        : null;
    final secondaryType = secondarySourceType;
    final secondaryOnline =
        secondaryType != null &&
        secondarySourceStatus?.state == VideoSourceState.streaming &&
        ((secondaryType != VideoSourceType.remotePhone &&
                secondaryType != VideoSourceType.esp32) ||
            (secondaryRemoteStatus?.online != false &&
                secondaryRemoteStatus?.isStale() != true));
    final secondaryTelemetry = switch (secondaryType) {
      VideoSourceType.localCamera => localDevice,
      VideoSourceType.remotePhone => secondaryRemoteStatus?.device,
      VideoSourceType.rtsp => null,
      VideoSourceType.esp32 => secondaryRemoteStatus?.device,
      null => null,
    };
    final secondaryDetail =
        (secondaryType == VideoSourceType.remotePhone ||
                secondaryType == VideoSourceType.esp32) &&
            secondaryRemoteStatus?.networkLatencyMs != null
        ? '${secondaryRemoteStatus!.networkLatencyMs} ms'
        : secondaryOnline
        ? 'Imagem ativa'
        : 'Sem imagem';

    if (embedded) {
      return _buildCompactCameraStrip(context,
          transmitterTelemetry: transmitterTelemetry,
          transmitterOnline: transmitterOnline,
          secondaryTelemetry: secondaryTelemetry,
          secondaryOnline: secondaryOnline);
    }
    final scheme = Theme.of(context).colorScheme;
    final dividerColor = embedded
        ? scheme.outlineVariant.withValues(alpha: 0.56)
        : Colors.white.withValues(alpha: 0.18);
    return Material(
      color: embedded
          ? scheme.surfaceContainerLow
          : Colors.black.withValues(alpha: 0.76),
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(embedded ? 16 : 8),
        side: embedded
            ? BorderSide(color: scheme.primary.withValues(alpha: 0.28))
            : BorderSide.none,
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: SizedBox(
          height: embedded ? 52 : 40,
          child: Row(
            children: [
              Expanded(
                child: _DeviceStatusItem(
                  label: embedded && onModelTap != null ? 'Receptor IA'
                      : embedded ? 'Receptor (IA)' : 'Receptor',
                  telemetry: localDevice,
                  online: receiverActive,
                  detail: receiverActive
                      ? (aiEnabled ? 'IA ativa' : 'IA desligada')
                      : 'Verificando',
                  showBattery: true,
                  embedded: embedded,
                ),
              ),
              Container(
                width: 1,
                height: 24,
                color: dividerColor,
              ),
              Expanded(
                child: _DeviceStatusItem(
                  label: transmitterLabel,
                  telemetry: sourceType == VideoSourceType.rtsp
                      ? null
                      : transmitterTelemetry,
                  online: transmitterOnline,
                  detail:
                      latency ??
                      (transmitterOnline ? 'Imagem ativa' : 'Sem imagem'),
                  showBattery: remoteSource,
                  embedded: embedded,
                ),
              ),
              if (secondaryType != null) ...[
                Container(
                  width: 1,
                  height: 24,
                  color: dividerColor,
                ),
                Expanded(
                  child: _DeviceStatusItem(
                    label: secondaryLabel ?? 'Câmera 2',
                    telemetry: secondaryTelemetry,
                    online: secondaryOnline,
                    detail: secondaryDetail,
                    showBattery:
                        secondaryType == VideoSourceType.remotePhone ||
                        secondaryType == VideoSourceType.esp32,
                    embedded: embedded,
                  ),
                ),
              ],
              if (onModelTap != null) ...[
                _AiStripAction(
                  icon: Icons.tune_rounded,
                  tooltip: 'Escolher modelo de IA',
                  onTap: onModelTap!,
                  embedded: embedded,
                ),
                const SizedBox(width: 3),
              ],
              if (onDiagnosticTap != null) ...[
                _AiStripAction(
                  icon: Icons.monitor_heart_outlined,
                  tooltip: 'Testar e diagnosticar IA',
                  onTap: onDiagnosticTap!,
                  embedded: embedded,
                ),
                const SizedBox(width: 3),
              ],
              if (onModelTap == null && onDiagnosticTap == null) Padding(
                padding: const EdgeInsets.only(right: 2),
                child: Icon(
                  Icons.chevron_right_rounded,
                  size: 16,
                  color: embedded ? scheme.onSurfaceVariant : Colors.white70,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildCompactCameraStrip(
    BuildContext context, {
    required DeviceTelemetrySnapshot? transmitterTelemetry,
    required bool transmitterOnline,
    required DeviceTelemetrySnapshot? secondaryTelemetry,
    required bool secondaryOnline,
  }) {
    final scheme = Theme.of(context).colorScheme;
    final firstName = primaryLabel?.trim();
    final cameraName = firstName != null && firstName.isNotEmpty && firstName != 'Local' && firstName != 'Minha Câmera'
        ? firstName
        : switch (sourceType) {
            VideoSourceType.localCamera => 'Câmera local',
            VideoSourceType.rtsp => 'Câmera RTSP',
            VideoSourceType.remotePhone => 'Câmera remota',
            VideoSourceType.esp32 => 'Câmera ESP32',
          };
    return Container(
      height: 59,
      padding: const EdgeInsets.all(4),
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: scheme.primary.withValues(alpha: 0.26)),
      ),
      child: Row(
        children: [
          Expanded(
            child: _CompactCameraTelemetryCard(
              label: cameraName,
              telemetry: transmitterTelemetry,
              online: transmitterOnline,
              local: sourceType == VideoSourceType.localCamera,
              onTap: onTap,
            ),
          ),
          if (secondarySourceType != null) ...[
            const SizedBox(width: 4),
            Expanded(
              child: _CompactCameraTelemetryCard(
                label: secondaryLabel ?? 'Câmera 2',
                telemetry: secondaryTelemetry,
                online: secondaryOnline,
                local: secondarySourceType == VideoSourceType.localCamera,
                onTap: onTap,
              ),
            ),
          ],
          if (onModelTap != null) ...[
            const SizedBox(width: 4),
            _AiStripAction(
              icon: Icons.psychology_outlined,
              tooltip: 'Escolher modelo de IA',
              onTap: onModelTap!,
              embedded: true,
            ),
          ],
          if (onDiagnosticTap != null) ...[
            const SizedBox(width: 3),
            _AiStripAction(
              icon: Icons.monitor_heart_outlined,
              tooltip: 'Testar e diagnosticar IA',
              onTap: onDiagnosticTap!,
              embedded: true,
            ),
          ],
        ],
      ),
    );
  }
}

class _CompactCameraTelemetryCard extends StatelessWidget {
  const _CompactCameraTelemetryCard({
    required this.label,
    required this.telemetry,
    required this.online,
    required this.local,
    required this.onTap,
  });

  final String label;
  final DeviceTelemetrySnapshot? telemetry;
  final bool online;
  final bool local;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final battery = telemetry?.batteryPercent;
    final temp = telemetry?.batteryTemperatureC;
    final batteryText = battery == null ? '—' : '$battery%';
    // Temperatura corresponde à bateria informada pela telemetria Android,
    // não à temperatura da lente/câmera. Não inventar valor indisponível.
    final temperatureText = temp == null ? '—' : '${temp.toStringAsFixed(0)}°C';
    return Material(
      color: scheme.surface,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(12),
        side: BorderSide(color: scheme.outlineVariant.withValues(alpha: 0.7)),
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 5),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Row(children: [
                Icon(Icons.circle, color: online ? const Color(0xFF69D59C) : scheme.error, size: 8),
                const SizedBox(width: 4),
                Icon(Icons.videocam_rounded, size: 13, color: scheme.onSurfaceVariant),
                const SizedBox(width: 3),
                Expanded(child: Text(label, maxLines: 1, overflow: TextOverflow.ellipsis,
                  style: TextStyle(color: scheme.onSurface, fontSize: 10, fontWeight: FontWeight.w800))),
                Icon(local ? Icons.phone_android_rounded : Icons.wifi_rounded,
                  size: 17, color: scheme.primary),
              ]),
              const SizedBox(height: 3),
              Wrap(alignment: WrapAlignment.center, spacing: 7, crossAxisAlignment: WrapCrossAlignment.center, children: [
                Icon(telemetry?.batteryCharging == true ? Icons.battery_charging_full_rounded : Icons.battery_std_rounded,
                  size: 13, color: scheme.onSurfaceVariant),
                Text(batteryText, style: TextStyle(fontSize: 10, color: scheme.onSurface)),
                Icon(Icons.thermostat_rounded, size: 13, color: scheme.onSurfaceVariant),
                Text(temperatureText, style: TextStyle(fontSize: 10, color: scheme.onSurface)),
              ]),
            ],
          ),
        ),
      ),
    );
  }
}

class _DeviceStatusItem extends StatelessWidget {
  const _DeviceStatusItem({
    required this.label,
    required this.telemetry,
    required this.online,
    required this.detail,
    required this.showBattery,
    this.embedded = false,
  });

  final String label;
  final DeviceTelemetrySnapshot? telemetry;
  final bool online;
  final String detail;
  final bool showBattery;
  final bool embedded;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final battery = telemetry?.batteryPercent;
    final charging = telemetry?.batteryCharging == true;
    final statusColor = online
        ? const Color(0xFF69D59C)
        : const Color(0xFFFFB4AB);
    final titleColor = embedded ? scheme.onSurface : Colors.white;
    final detailColor = embedded
        ? scheme.onSurfaceVariant
        : Colors.white.withValues(alpha: 0.72);
    final iconColor = embedded ? scheme.onSurfaceVariant : Colors.white70;
    final batteryColor = embedded
        ? (battery == null ? scheme.onSurfaceVariant : scheme.onSurface)
        : (battery == null ? Colors.white54 : Colors.white);
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 9),
      child: Row(
        children: [
          Container(
            width: 7,
            height: 7,
            decoration: BoxDecoration(
              color: statusColor,
              shape: BoxShape.circle,
            ),
          ),
          const SizedBox(width: 7),
          Expanded(
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  label,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: TextStyle(
                    fontSize: 10,
                    fontWeight: FontWeight.w900,
                    color: titleColor,
                  ),
                ),
                Text(
                  detail,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: TextStyle(
                    fontSize: 9,
                    color: detailColor,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(width: 4),
          if (showBattery) ...[
            Icon(
              charging
                  ? Icons.battery_charging_full_rounded
                  : Icons.battery_5_bar_rounded,
              size: 15,
              color: batteryColor,
            ),
            const SizedBox(width: 2),
            Text(
              battery == null ? '—' : '$battery%',
              style: TextStyle(
                fontSize: 11,
                fontWeight: FontWeight.w900,
                color: titleColor,
              ),
            ),
          ] else
            Icon(
              Icons.videocam_outlined,
              size: 16,
              color: iconColor,
            ),
        ],
      ),
    );
  }
}
