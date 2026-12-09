import 'dart:async';
import 'dart:convert';

import 'package:flutter/material.dart';

import '../../widgets/uaisentinela_ui.dart';
import 'package:flutter/services.dart';

import 'battery_snapshot.dart';
import 'energy_export.dart';
import 'energy_run.dart';

class BackgroundEnergyScreen extends StatefulWidget {
  const BackgroundEnergyScreen({super.key});
  @override
  State<BackgroundEnergyScreen> createState() => _BackgroundEnergyScreenState();
}

class _BackgroundEnergyScreenState extends State<BackgroundEnergyScreen> with WidgetsBindingObserver {
  static const _channel = MethodChannel('uaisentinela/native');
  List<Map<String, dynamic>> _log = [], _tests = [];
  bool _active = false, _watchRequested = false, _busy = false, _loaded = false;
  String? _activeTest, _error;
  Timer? _timer;
  String _kind = 'Solar';
  int _minutes = 15;

  @override
  void initState() { super.initState(); WidgetsBinding.instance.addObserver(this); _resume(); }
  void _resume() { _timer?.cancel(); unawaited(_load()); _timer = Timer.periodic(const Duration(seconds: 15), (_) => unawaited(_load())); }
  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) { _resume(); } else { _timer?.cancel(); }
  }
  @override
  void dispose() { _timer?.cancel(); WidgetsBinding.instance.removeObserver(this); super.dispose(); }
  List<Map<String, dynamic>> _rows(String? text) => (jsonDecode(text ?? '[]') as List).whereType<Map<String, dynamic>>().toList();
  Future<void> _load() async {
    if (_busy || !mounted) return;
    setState(() => _busy = true);
    try {
      final active = await _channel.invokeMethod<bool>('myPhoneWatchStatus') ?? false;
      final watch = await _channel.invokeMapMethod<String, dynamic>('myPhoneWatchDetails');
      final test = await _channel.invokeMethod<String>('myPhoneTestStatus');
      final log = _rows(await _channel.invokeMethod<String>('myPhoneEnergyLog'));
      final tests = _rows(await _channel.invokeMethod<String>('myPhoneTestList'));
      if (mounted) setState(() { _active = active; _watchRequested = watch?['requested'] == true; _activeTest = test; _log = log; _tests = tests; _error = null; _loaded = true; });
    } catch (_) { if (mounted) setState(() => _error = 'Não foi possível ler o histórico.'); }
    finally { if (mounted) setState(() => _busy = false); }
  }
  Future<void> _start() async {
    if (_busy || !_loaded || _active || _watchRequested) return;
    final ok = await showDialog<bool>(context: context, builder: (context) => AlertDialog(scrollable: true, title: const Text('Iniciar teste em segundo plano?'),
      content: Text('$_kind · $_minutes minutos. O Android mostrará uma notificação para parar. As leituras ficam neste aparelho; intervalos podem variar com a suspensão.'),
      actions: [TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancelar')), FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Iniciar'))]));
    if (!mounted || ok != true) return;
    setState(() => _busy = true);
    try {
      if (await _channel.invokeMethod<bool>('requestNotificationPermission') != true || !mounted) return;
      if (await _channel.invokeMethod<bool>('myPhoneTestStart', {'kind': _kind, 'minutes': _minutes}) != true) throw StateError('Serviço ocupado');
      await Future<void>.delayed(const Duration(milliseconds: 500));
    } catch (_) { if (mounted) setState(() => _error = 'Não foi possível iniciar. Pare o monitoramento local antes de testar.'); }
    finally { if (mounted) { setState(() => _busy = false); unawaited(_load()); } }
  }
  Future<void> _stop() async {
    try { await _channel.invokeMethod<bool>('myPhoneWatchStop'); await Future<void>.delayed(const Duration(milliseconds: 350)); }
    catch (_) { if (mounted) setState(() => _error = 'Parada não confirmada. Use a notificação.'); }
    if (mounted) unawaited(_load());
  }
  Future<void> _clearLog() async {
    final ok = await showDialog<bool>(context: context, builder: (context) => AlertDialog(scrollable: true, title: const Text('Apagar histórico contínuo?'),
      content: const Text('Os testes salvos serão mantidos.'), actions: [TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancelar')), FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Apagar'))]));
    if (!mounted || ok != true) return;
    try { await _channel.invokeMethod<bool>('myPhoneClearEnergyLog'); await _load(); }
    catch (_) { if (mounted) setState(() => _error = 'Não foi possível apagar o histórico.'); }
  }
  Future<void> _export(List<Map<String, dynamic>> rows, String format, {bool reports = false}) async {
    try { await EnergyExport.share(rows, format, reports: reports); }
    catch (_) { if (mounted) setState(() => _error = 'Não foi possível exportar.'); }
  }
  Future<void> _details(Map<String, dynamic> test) async {
    try {
      final rows = _rows(await _channel.invokeMethod<String>('myPhoneTestDetails', {'id': test['id']}));
      final readings = rows.where((r) => r['sample'] is Map).map((r) => BatterySnapshot.fromMap(Map<Object?, Object?>.from(r['sample'] as Map))).where((r) => r.sampledAt != null && r.number('elapsedMs') != null).toList();
      EnergyRun? run;
      if (readings.isNotEmpty) {
        run = EnergyRun(test['kind'] as String, (test['targetMinutes'] as num).toInt(), readings.first, maxGapMs: 30000);
        for (final reading in readings.skip(1)) { run.add(reading); }
      }
      final reason = rows.isEmpty ? 'Indisponível' : rows.last['reason']?.toString() ?? (_activeTest == test['id'] ? 'Em andamento' : 'Interrompido sem encerramento registrado');
      final measured = run;
      final report = measured?.report(reason);
      if (!mounted) return;
      String metric(String key, String unit) => report?[key] is num ? '${(report![key] as num).toStringAsFixed(1)} $unit' : '—';
      await showDialog<void>(context: context, builder: (context) => AlertDialog(title: Text('${test['kind']} · $reason'), content: SingleChildScrollView(child: Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
        Text('${readings.length} leituras'),
        if (measured != null) ...[Text('Duração observada: ${measured.elapsedMs ~/ 60000} min ${measured.elapsedMs ~/ 1000 % 60} s'), Text('Bateria: ${measured.initialPercent ?? '—'}% → ${measured.finalPercent ?? '—'}%'),
          Text('Corrente média: ${metric('meanMa', 'mA')}'), Text('Mínima: ${metric('minimumMa', 'mA')}'), Text('Máxima: ${metric('maximumMa', 'mA')}'),
          Text('Temperatura média: ${metric('meanTemperatureC', '°C')}'), Text('Máxima: ${metric('maxTemperatureC', '°C')}'),
          Text('Cobertura de corrente: ${measured.elapsedMs == 0 ? '—' : (measured.validCurrentMs * 100 / measured.elapsedMs).toStringAsFixed(0)}%'),
          Text(measured.forecastMinutes == null ? 'Previsão indisponível' : 'Previsão pela tendência: ${measured.forecastMinutes} min')],
      ])), actions: [if (report != null) TextButton(onPressed: () => _export([Map<String, dynamic>.from(report)], 'csv', reports: true), child: const Text('CSV')), if (report != null) TextButton(onPressed: () => _export([Map<String, dynamic>.from(report)], 'json', reports: true), child: const Text('JSON')), TextButton(onPressed: () => Navigator.pop(context), child: const Text('Fechar'))]));
    } catch (_) { if (mounted) setState(() => _error = 'Não foi possível abrir este teste.'); }
  }
  String _date(Object? value) => value is num ? DateTime.fromMillisecondsSinceEpoch(value.toInt()).toLocal().toString().split('.').first : '—';
  @override
  Widget build(BuildContext context) => Scaffold(appBar: UaiSentinelaModuleHeader(title: 'Energia em segundo plano', actions: [IconButton(onPressed: _busy ? null : () => unawaited(_load()), icon: const Icon(Icons.refresh))]),
    body: SafeArea(child: ListView(padding: const EdgeInsets.all(16), children: [
      const Text('Somente dados locais. O monitor registra enquanto o serviço estiver ativo; não há garantia de intervalos durante a suspensão do Android.'),
      if (_busy) const LinearProgressIndicator(),
      if (_error != null) Text(_error!),
      Text(_activeTest != null ? 'Teste em andamento' : _active ? 'Monitoramento contínuo ativo' : _watchRequested ? 'Monitoramento interrompido · desative antes de testar' : 'Serviço parado'),
      if (_active || _watchRequested) OutlinedButton.icon(onPressed: _busy ? null : () => unawaited(_stop()), icon: const Icon(Icons.stop), label: const Text('Parar serviço')),
      if (!_active && !_watchRequested) Wrap(spacing: 12, crossAxisAlignment: WrapCrossAlignment.center, children: [
        DropdownButton<String>(value: _kind, items: ['Solar','Elétrico','Descarga','Livre'].map((x) => DropdownMenuItem(value: x, child: Text(x))).toList(), onChanged: (x) { if (x != null) setState(() => _kind = x); }),
        DropdownButton<int>(value: _minutes, items: [5,6,8,10,15,20,25,30].map((x) => DropdownMenuItem(value: x, child: Text('$x min'))).toList(), onChanged: (x) { if (x != null) setState(() => _minutes = x); }),
        FilledButton(onPressed: !_loaded || _busy ? null : () => unawaited(_start()), child: const Text('Iniciar teste')),
      ]),
      const Divider(), Text('Testes em segundo plano (${_tests.length})', style: Theme.of(context).textTheme.titleLarge),
      for (final test in _tests) ListTile(title: Text('${test['kind']} · ${test['targetMinutes']} min'), subtitle: Text('${_date(test['startedMs'])} · ${test['id'] == _activeTest ? 'Em andamento' : test['reason']}'), onTap: () => unawaited(_details(test))),
      const Divider(), Text('Histórico contínuo (${_log.length} leituras)', style: Theme.of(context).textTheme.titleLarge),
      Wrap(spacing: 8, children: [TextButton(onPressed: _busy || _log.isEmpty ? null : () => _export(_log, 'csv'), child: const Text('CSV')), TextButton(onPressed: _busy || _log.isEmpty ? null : () => _export(_log, 'json'), child: const Text('JSON')), TextButton(onPressed: _busy || _log.isEmpty ? null : () => unawaited(_clearLog()), child: const Text('Apagar'))]),
      const Text('Últimas 30 leituras exibidas. Armazenamento rotativo limitado a cerca de 256 KiB.'),
      for (final row in _log.reversed.take(30)) ListTile(dense: true, title: Text('${row['levelPercent'] ?? '—'}% · ${row['currentMa'] ?? '—'} mA · ${row['temperatureC'] ?? '—'} °C'), subtitle: Text(_date(row['updatedMs']))),
    ])));
}
