import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../models/map_weather.dart';
import '../modules/meu_celular/battery_snapshot.dart';
import '../services/location_tracking_service.dart';
import '../services/map_weather_policy.dart';
import '../services/map_weather_service.dart';

/// A foreground dashboard, not a new weather, battery or synchronization service.
class ClockDashboardScreen extends StatefulWidget {
  const ClockDashboardScreen({super.key});

  @override
  State<ClockDashboardScreen> createState() => _ClockDashboardScreenState();
}

class _ClockDashboardScreenState extends State<ClockDashboardScreen>
    with WidgetsBindingObserver {
  static const _native = MethodChannel('uaisentinela/native');
  static const _launcher = MethodChannel('uaisentinela/launcher');
  final _weather = MapWeatherService.instance;
  final _location = LocationTrackingService.instance;
  Timer? _timer;
  DateTime _now = DateTime.now();
  DateTime? _lastLocalRead;
  BatterySnapshot? _battery;
  Map<String, Object?>? _sync;
  bool _localBusy = false;
  bool _weatherBusy = false;
  bool _weatherReady = false;
  bool _foreground = true;
  String? _weatherNotice;

  bool get _visible => mounted && _foreground &&
      ModalRoute.of(context)?.isCurrent == true;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (!_visible) return;
      _startClock();
      unawaited(_refreshWeather(requestPermission: false));
    });
  }

  void _startClock() {
    _timer?.cancel();
    _lastLocalRead = null;
    if (_visible) _tick();
    _timer = Timer.periodic(const Duration(seconds: 1), (_) {
      if (_visible) _tick();
    });
  }

  void _tick() {
    final now = DateTime.now();
    setState(() => _now = now);
    final previous = _lastLocalRead;
    if (previous == null || now.isBefore(previous) ||
        now.difference(previous) >= const Duration(seconds: 15)) {
      _lastLocalRead = now;
      unawaited(_refreshLocal());
    }
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    _foreground = state == AppLifecycleState.resumed;
    if (_foreground) {
      _startClock();
    } else {
      _timer?.cancel();
    }
  }

  Future<void> _refreshLocal() async {
    if (!_visible || _localBusy) return;
    _localBusy = true;
    BatterySnapshot? battery;
    Map<String, Object?>? sync;
    try {
      final raw = await _native.invokeMapMethod<Object?, Object?>('myPhoneBattery');
      if (raw != null) battery = BatterySnapshot.fromMap(raw);
    } catch (_) {
      // Missing readings stay unavailable, not zero.
    }
    try {
      if (_visible) sync = await _launcher.invokeMapMethod<String, Object?>('alSystemsLocalStatus');
    } catch (_) {
      // No credentials or network requests belong in this dashboard.
    } finally {
      _localBusy = false;
    }
    if (mounted) setState(() { _battery = battery; _sync = sync; });
  }

  Future<void> _refreshWeather({required bool requestPermission}) async {
    if (!_visible || _weatherBusy) return;
    setState(() { _weatherBusy = true; _weatherNotice = null; });
    try {
      await _weather.initialize();
      if (!_visible) return;
      final availability = await _location.ensureAvailable(requestPermission: requestPermission);
      if (!mounted) return;
      if (availability != LocationTrackingAvailability.ready) {
        setState(() {
          _weatherReady = false;
          _weatherNotice = availability == LocationTrackingAvailability.servicesDisabled
              ? 'Ative a localização para consultar a previsão.'
              : 'Autorize a localização para consultar a previsão.';
        });
        return;
      }
      if (!_visible) return;
      final point = await _location.currentPosition();
      if (!_visible) return;
      // Shares the same cache, throttling and offline fallback as Mapas.
      await _weather.refreshForLocation(latitude: point.latitude, longitude: point.longitude);
      if (mounted) setState(() { _weatherReady = true; _weatherNotice = _weather.lastError; });
    } catch (_) {
      if (mounted) setState(() => _weatherNotice = 'Não foi possível atualizar a localização ou a previsão.');
    } finally {
      if (mounted) setState(() => _weatherBusy = false);
    }
  }

  @override
  void dispose() {
    _timer?.cancel();
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  String _dateTime(BuildContext context, DateTime value) {
    final local = value.toLocal();
    final labels = MaterialLocalizations.of(context);
    return '${labels.formatCompactDate(local)} · ${labels.formatTimeOfDay(TimeOfDay.fromDateTime(local), alwaysUse24HourFormat: true)}';
  }

  Widget _section(String title, List<Widget> children) => Card(
    child: Padding(
      padding: const EdgeInsets.all(16),
      child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Text(title, style: Theme.of(context).textTheme.titleMedium),
        const SizedBox(height: 8),
        ...children,
      ]),
    ),
  );

  Widget _weatherCard(BuildContext context) {
    final snapshot = _weather.snapshot;
    final stale = MapWeatherPolicy.onlineOutdated(snapshot, now: _now);
    final temp = MapWeatherPolicy.currentValue(snapshot, snapshot.temperatureC, now: _now);
    final condition = MapWeatherPolicy.conditionLabel(
      MapWeatherPolicy.currentValue(snapshot, snapshot.weatherCode, now: _now)?.value);
    final current = [if (temp != null) '${temp.value.toStringAsFixed(1)} °C (${temp.source.label})',
      if (condition != null) condition].join(' · ');
    final hours = snapshot.hourlyForecast.where((hour) => hour.time.isAfter(_now)).take(6);
    return _section('Previsão do tempo', [
      if (_weatherBusy) const LinearProgressIndicator(),
      if (_weatherReady) ...[
        Text(current.isEmpty ? 'Condições atuais indisponíveis' : current),
        if (snapshot.onlineUpdatedAt != null)
          Text('Open-Meteo · ${_dateTime(context, snapshot.onlineUpdatedAt!)}${stale ? ' · cache desatualizado' : ''}'),
        if (hours.isEmpty) const Text('Previsão horária indisponível'),
        if (hours.isNotEmpty) SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Row(crossAxisAlignment: CrossAxisAlignment.start, children: [
            for (final hour in hours) SizedBox(width: 108, child: Padding(
              padding: const EdgeInsets.only(top: 8, right: 8, bottom: 4),
              child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
                Text(MaterialLocalizations.of(context).formatTimeOfDay(TimeOfDay.fromDateTime(hour.time.toLocal()), alwaysUse24HourFormat: true)),
                Text('${hour.temperatureC?.toStringAsFixed(0) ?? '—'} °C', style: Theme.of(context).textTheme.titleMedium),
                Text('Chuva: ${hour.precipitationProbabilityPercent?.toStringAsFixed(0) ?? '—'}%'),
                Text(MapWeatherPolicy.conditionLabel(hour.weatherCode) ?? 'Sem condição', maxLines: 2, overflow: TextOverflow.ellipsis),
              ]),
            )),
          ]),
        ),
      ] else if (!_weatherBusy) const Text('Previsão local ainda indisponível.'),
      if (_weatherNotice != null) Text(_weatherNotice!),
      TextButton.icon(onPressed: _weatherBusy ? null : () => _refreshWeather(requestPermission: true),
        icon: const Icon(Icons.refresh), label: const Text('Atualizar previsão')),
    ]);
  }

  @override
  Widget build(BuildContext context) {
    final battery = _battery;
    final percent = battery?.percent;
    final temperature = battery?.temperatureC;
    final current = battery?.currentMa;
    final confirmed = DateTime.tryParse(_sync?['confirmedAt']?.toString() ?? '');
    final labels = MaterialLocalizations.of(context);
    final time = labels.formatTimeOfDay(TimeOfDay.fromDateTime(_now), alwaysUse24HourFormat: true);
    return Scaffold(
      appBar: AppBar(title: const Text('Relógio')),
      body: ListView(padding: const EdgeInsets.all(12), children: [
        Center(child: Text('$time:${_now.second.toString().padLeft(2, '0')}',
          style: Theme.of(context).textTheme.displayMedium)),
        Center(child: Text(labels.formatFullDate(_now))),
        const SizedBox(height: 12),
        _weatherCard(context),
        _section('Bateria', [
          Text(percent == null ? 'Leitura indisponível' : '$percent%', style: Theme.of(context).textTheme.headlineSmall),
          if (percent != null) LinearProgressIndicator(value: percent / 100),
          Text(battery?.estimateLabel ?? 'Autonomia indisponível'),
          if (temperature != null) Text('Temperatura: ${temperature.toStringAsFixed(1)} °C'),
          if (current != null) Text('${battery?.direction ?? 'Corrente'}: ${current.toStringAsFixed(0)} mA'),
        ]),
        _section('AL Sistemas', [
          Text(_sync?['status']?.toString() ?? 'Estado indisponível'),
          if (_sync?['network'] != null) Text(_sync!['network'].toString()),
          Text('Última sincronização confirmada: ${confirmed == null ? 'não registrada' : _dateTime(context, confirmed)}'),
          if (_sync?['pending'] == true) const Text('Envio pendente'),
          const Text('Estado local; não confirma uma conexão ativa ao servidor.'),
          TextButton.icon(onPressed: () async {
            try { await _launcher.invokeMethod<bool>('openAlSystems'); }
            catch (_) { if (context.mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Central AL Sistemas indisponível'))); }
          }, icon: const Icon(Icons.sync), label: const Text('Abrir AL Sistemas')),
        ]),
      ]),
    );
  }
}
