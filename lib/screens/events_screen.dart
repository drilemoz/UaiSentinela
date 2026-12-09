import '../app/launcher_module_routes.dart';
import 'dart:async';
import 'dart:io';

import 'package:flutter/material.dart';

import '../core/uaisentinela_design.dart';

import '../widgets/uaisentinela_ui.dart';
import 'package:vlc_player/vlc_player.dart';

import '../models/monitor_event.dart';
import '../models/object_filter_catalog.dart';
import '../services/event_history_service.dart';
import '../services/vehicle_capture_service.dart';
import '../widgets/vehicle_plate_section.dart';
import '../services/native_platform_service.dart';
import '../widgets/main_navigation_bar.dart';
import '../widgets/main_navigation_routes.dart';
import '../widgets/export_destination_dialog.dart';
import 'settings_screen.dart';

part 'events_screen_components.dart';
part 'events_screen_actions.dart';

enum _HistoryGroupFilter { all, people, automobiles, animals }

class EventsScreen extends StatefulWidget {
  const EventsScreen({super.key});

  @override
  State<EventsScreen> createState() => _EventsScreenState();
}

class _EventsScreenState extends State<EventsScreen> {
  final EventHistoryService _history = EventHistoryService.instance;
  final NativePlatformService _native = NativePlatformService.instance;
  final VehicleCaptureService _vehicleCapture = VehicleCaptureService.instance;
  bool _automaticVehicleCapture = false;
  bool _loading = true;
  String? _loadError;
  _HistoryGroupFilter _groupFilter = _HistoryGroupFilter.all;
  static const _allCameras = '__all_cameras__';
  String _cameraFilter = _allCameras;

  @override
  void initState() {
    super.initState();
    unawaited(_load());
  }

  Future<void> _load() async {
    try {
      await Future.wait(<Future<void>>[
        _history.initialize(),
        _vehicleCapture.initialize(),
      ]);
      if (!mounted) return;
      setState(() {
        _loading = false;
        _loadError = null;
        _automaticVehicleCapture = _vehicleCapture.enabled;
      });
    } catch (_) {
      if (!mounted) return;
      setState(() {
        _loading = false;
        _loadError = 'Não foi possível abrir o histórico.';
      });
    }
  }

  // Deve permanecer no State: extensões não podem chamar setState diretamente.
  void _refreshAfterPlateChange() {
    if (mounted) setState(() {});
  }

  bool _isRelevant(MonitorEvent event) {
    if (event.type == MonitorEventType.cameraObstructed ||
        event.type == MonitorEventType.cameraMoved) {
      return false;
    }
    return ObjectFilterCatalog.groupKeyForLabel(event.label) != null;
  }

  List<MonitorEvent> get _relevantEvents =>
      _history.events.where(_isRelevant).toList(growable: false);

  List<MonitorEvent> get _filteredEvents {
    return _relevantEvents.where((event) {
      final group = ObjectFilterCatalog.groupKeyForLabel(event.label);
      final groupMatches = switch (_groupFilter) {
        _HistoryGroupFilter.all => true,
        _HistoryGroupFilter.people => group == 'person',
        _HistoryGroupFilter.automobiles => group == 'vehicle',
        _HistoryGroupFilter.animals => group == 'animal',
      };
      if (!groupMatches) return false;
      if (_cameraFilter != _allCameras && event.source != _cameraFilter) return false;
      return true;
    }).toList(growable: false);
  }

  void _navigateMain(int index) =>
      navigateToMainDestination(context, index, currentIndex: 1);

  void _openSettings() {
    Navigator.of(context).push(
      sharedScreenRoute(const SettingsScreen()),
    );
  }

  Future<void> _delete(MonitorEvent event) async {
    await _history.deleteEvent(event.id);
    if (mounted) setState(() {});
  }

  Future<void> _clear() async {
    if (_relevantEvents.isEmpty) return;
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        scrollable: true,
        title: const Text('Limpar histórico?'),
        content: const Text(
          'As detecções e seus registros visuais serão removidos. Os registros técnicos do Diagnóstico são separados.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext, false),
            child: const Text('Cancelar'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(dialogContext, true),
            child: const Text('Limpar'),
          ),
        ],
      ),
    );
    if (confirmed != true) return;
    await _history.clear();
    if (!mounted) return;
    setState(() {
      _groupFilter = _HistoryGroupFilter.all;
      _cameraFilter = _allCameras;
    });
  }

  @override
  Widget build(BuildContext context) {
    final relevant = _relevantEvents;
    final events = _filteredEvents;
    final cameras = relevant.map((event) => event.source).toSet().toList()..sort();

    Widget filters() => Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(
              '${events.length} registro${events.length == 1 ? '' : 's'} visível${events.length == 1 ? '' : 'eis'}',
              style: const TextStyle(fontWeight: FontWeight.w800),
            ),
            const SizedBox(height: 8),
            Wrap(spacing: 8, runSpacing: 8, children: [
                  _filterChip(
                    'Todos',
                    Icons.done_all_rounded,
                    _HistoryGroupFilter.all,
                  ),
                  _filterChip(
                    'Pessoas',
                    Icons.person_outline_rounded,
                    _HistoryGroupFilter.people,
                  ),
                  _filterChip(
                    'Veículos',
                    Icons.directions_car_outlined,
                    _HistoryGroupFilter.automobiles,
                  ),
                  _filterChip(
                    'Animais',
                    Icons.pets_outlined,
                    _HistoryGroupFilter.animals,
                  ),
            ]),
            const SizedBox(height: 10),
            DropdownButtonFormField<String>(
              isExpanded: true,
              key: ValueKey(_cameraFilter),
              initialValue: cameras.contains(_cameraFilter) ? _cameraFilter : _allCameras,
              decoration: const InputDecoration(
                prefixIcon: Icon(Icons.videocam_outlined),
                labelText: 'Câmera',
              ),
              items: <DropdownMenuItem<String>>[
                const DropdownMenuItem<String>(
                  value: _allCameras,
                  child: Text('Todas as câmeras'),
                ),
                ...cameras.map(
                  (camera) => DropdownMenuItem<String>(
                    value: camera,
                    child: Text(camera, overflow: TextOverflow.ellipsis),
                  ),
                ),
              ],
              onChanged: (value) {
                if (value != null) setState(() => _cameraFilter = value);
              },
            ),
            SwitchListTile.adaptive(
              contentPadding: EdgeInsets.zero,
              title: const Text('Fotografar veículos automaticamente'),
              subtitle: const Text(
                'Com IA ativa, salva carros, motos, ônibus e caminhões. '
                'Requer duas detecções e limita fotos repetidas. '
                'O OCR de placa só roda ao tocar no registro.',
              ),
              value: _automaticVehicleCapture,
              onChanged: (enabled) async {
                try {
                  await _vehicleCapture.setEnabled(enabled);
                  if (mounted) {
                    setState(() => _automaticVehicleCapture = enabled);
                  }
                } catch (_) {
                  if (context.mounted) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      const SnackBar(content: Text(
                        'Não foi possível salvar a opção de fotos automáticas.',
                      )),
                    );
                  }
                }
              },
            ),
            const SizedBox(height: 10),
            Text(
              'Pessoas, Automóveis e Animais ficam aqui. Obstrução, conexão e erros ficam em Diagnóstico.',
              style: Theme.of(context).textTheme.bodySmall,
            ),
          ],
        );

    Widget eventList() => events.isEmpty
        ? const _EmptyHistory()
        : ListView.separated(
            padding: const EdgeInsets.fromLTRB(UaiSentinelaSpacing.md, UaiSentinelaSpacing.sm, UaiSentinelaSpacing.md, 24),
            itemCount: events.length,
            separatorBuilder: (_, _) => const SizedBox(height: 9),
            itemBuilder: (context, index) {
              final event = events[index];
              return _HistoryCard(
                event: event,
                onOpen: () => _openEvent(event),
                onDelete: () => unawaited(_requestDelete(event)),
              );
            },
          );

    return AdaptiveMainScaffold(
      currentIndex: 1,
      onDestinationSelected: _navigateMain,
      appBar: UaiSentinelaModuleHeader(
        title: 'Histórico',
        actions: [
          IconButton(
            tooltip: 'Configurações',
            onPressed: _openSettings,
            icon: const Icon(Icons.settings_outlined),
          ),
          PopupMenuButton<String>(
            tooltip: 'Opções do histórico',
            onSelected: (value) {
              if (value == 'clear') unawaited(_clear());
            },
            itemBuilder: (context) => [
              PopupMenuItem(
                value: 'clear',
                enabled: relevant.isNotEmpty && !_loading,
                child: const ListTile(
                  dense: true,
                  contentPadding: EdgeInsets.zero,
                  leading: Icon(Icons.delete_sweep_outlined),
                  title: Text('Limpar histórico'),
                ),
              ),
            ],
          ),
        ],
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : _loadError != null
              ? _LoadError(message: _loadError!, onRetry: _load)
              : SafeArea(
                  child: LayoutBuilder(
                    builder: (context, constraints) {
                      if (constraints.maxWidth >= 760) {
                        return Row(
                          crossAxisAlignment: CrossAxisAlignment.stretch,
                          children: [
                            SizedBox(
                              width: 300,
                              child: SingleChildScrollView(
                                padding: const EdgeInsets.fromLTRB(UaiSentinelaSpacing.md, UaiSentinelaSpacing.sm, UaiSentinelaSpacing.md, 24),
                                child: filters(),
                              ),
                            ),
                            VerticalDivider(
                              width: 1,
                              color: Theme.of(context)
                                  .colorScheme
                                  .outline
                                  .withValues(alpha: 0.12),
                            ),
                            Expanded(child: eventList()),
                          ],
                        );
                      }
                      return CustomScrollView(slivers: [
                        SliverToBoxAdapter(child: Padding(
                          padding: const EdgeInsets.fromLTRB(UaiSentinelaSpacing.md, 8, UaiSentinelaSpacing.md, 4),
                          child: Card(child: ExpansionTile(
                            title: const Text('Filtros e captura'),
                            subtitle: Text('${events.length} registro(s)'),
                            maintainState: true,
                            childrenPadding: const EdgeInsets.all(UaiSentinelaSpacing.md),
                            children: [filters()],
                          )),
                        )),
                        if (events.isEmpty)
                          const SliverToBoxAdapter(child: _EmptyHistory())
                        else SliverPadding(
                          padding: const EdgeInsets.fromLTRB(UaiSentinelaSpacing.md, 8, UaiSentinelaSpacing.md, 24),
                          sliver: SliverList(delegate: SliverChildBuilderDelegate((context, index) {
                            final event = events[index];
                            return Padding(padding: const EdgeInsets.only(bottom: UaiSentinelaSpacing.sm), child: _HistoryCard(
                              event: event,
                              onOpen: () => _openEvent(event),
                              onDelete: () => unawaited(_requestDelete(event)),
                            ));
                          }, childCount: events.length)),
                        ),
                      ]);
                    },
                  ),
                ),
    );
  }

  Widget _filterChip(
    String label,
    IconData icon,
    _HistoryGroupFilter filter,
  ) {
    final selected = _groupFilter == filter;
    return FilterChip(
      avatar: Icon(icon, size: 18),
      label: Text(label),
      selected: selected,
      materialTapTargetSize: MaterialTapTargetSize.padded,
      visualDensity: VisualDensity.standard,
      onSelected: (_) => setState(() => _groupFilter = filter),
    );
  }
}
