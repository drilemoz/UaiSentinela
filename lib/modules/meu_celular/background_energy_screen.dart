import 'dart:async';
import 'dart:convert';

import 'package:flutter/material.dart';

import '../../widgets/uaisentinela_ui.dart';
import 'package:flutter/services.dart';

import 'battery_snapshot.dart';
import 'energy_export.dart';
import 'energy_run.dart';
import 'energy_ui.dart';

class BackgroundEnergyScreen extends StatefulWidget {
  const BackgroundEnergyScreen({super.key, this.initialKind = 'Solar', this.initialMinutes = 30, this.laboratory = false, this.equipment = ''});
  final String initialKind;
  final int initialMinutes;
  final bool laboratory;
  final String equipment;
  @override
  State<BackgroundEnergyScreen> createState() => _BackgroundEnergyScreenState();
}

class _BackgroundEnergyScreenState extends State<BackgroundEnergyScreen> with WidgetsBindingObserver {
  static const _channel = MethodChannel('uaisentinela/native');
  List<Map<String, dynamic>> _log = [], _tests = [];
  bool _active = false, _watchRequested = false, _busy = false, _loaded = false;
  String? _activeTest, _error, _finishedTest;
  Timer? _timer;
  late final String _kind = widget.initialKind;
  late final int _minutes = widget.initialMinutes;
  EnergyRun? _liveRun;
  List<({int ms, double? ma})> _points = [];
  bool _autoPrompted = false;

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
      final log = widget.laboratory ? <Map<String, dynamic>>[] : _rows(await _channel.invokeMethod<String>('myPhoneEnergyLog'));
      final tests = _rows(await _channel.invokeMethod<String>('myPhoneTestList'));
      EnergyRun? live;
      final points = <({int ms, double? ma})>[];
      if (test != null) {
        final meta = tests.where((row) => row['id'] == test).firstOrNull;
        if (meta != null) {
          final rows = _rows(await _channel.invokeMethod<String>('myPhoneTestDetails', {'id': test}));
          for (final row in rows) {
            if (row['sample'] is! Map) continue;
            final sample = BatterySnapshot.fromMap(Map<Object?, Object?>.from(row['sample'] as Map));
            if (sample.sampledAt == null || sample.number('elapsedMs') == null) continue;
            if (live == null) { live = EnergyRun(meta['kind'] as String, (meta['targetMinutes'] as num).toInt(), sample, maxGapMs: 30000); }
            else if (!live.add(sample)) { continue; }
            points.add((ms: live.elapsedMs, ma: sample.currentMa));
          }
        }
      }
      if (mounted) setState(() { if (_activeTest != null && test == null) _finishedTest = _activeTest; if (test != null) _finishedTest = null; _active = active; _watchRequested = watch?['requested'] == true; _activeTest = test; _log = log; _tests = tests; _liveRun = live; _points = points; _error = null; _loaded = true; });
    } catch (_) { if (mounted) setState(() => _error = 'Não foi possível ler o histórico.'); }
    finally { if (mounted) setState(() => _busy = false); }
    if (mounted && widget.laboratory && _loaded && !_autoPrompted) {
      _autoPrompted = true;
      if (!_active && !_watchRequested && _activeTest == null) unawaited(_start());
    }
  }
  Future<void> _start() async {
    if (_busy || !_loaded || _active || _watchRequested) return;
    final ok = await showDialog<bool>(context: context, builder: (context) => AlertDialog(scrollable: true, title: const Text('Iniciar teste em segundo plano?'),
      content: Text('${energyKindLabel(_kind)} · ${_minutes == 0 ? 'Livre (limite de 24 horas)' : '$_minutes minutos'}. O Android mostrará uma notificação para parar. As leituras ficam neste aparelho; intervalos podem variar com a suspensão.'),
      actions: [TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancelar')), FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Iniciar'))]));
    if (!mounted || ok != true) return;
    setState(() { _busy = true; _finishedTest = null; });
    try {
      if (await _channel.invokeMethod<bool>('requestNotificationPermission') != true || !mounted) return;
      if (await _channel.invokeMethod<bool>('myPhoneTestStart', {'kind': _kind, 'minutes': _minutes, 'equipment': widget.equipment}) != true) throw StateError('Serviço ocupado');
      await Future<void>.delayed(const Duration(milliseconds: 500));
    } catch (_) { if (mounted) setState(() => _error = 'Não foi possível iniciar. Pare o monitoramento local antes de testar.'); }
    finally { if (mounted) { setState(() => _busy = false); unawaited(_load()); } }
  }
  Future<void> _stop() async {
    if (_busy) return;
    setState(() => _busy = true);
    try { if (await _channel.invokeMethod<bool>('myPhoneWatchStop') != true) throw StateError('Parada não confirmada'); await Future<void>.delayed(const Duration(milliseconds: 350)); }
    catch (_) { if (mounted) setState(() => _error = 'Parada não confirmada. Use a notificação.'); }
    if (mounted) { setState(() => _busy = false); unawaited(_load()); }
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
      final report = measured == null ? null : {...measured.report(reason), if (test['equipment'] != null) 'equipment': test['equipment']};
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
  String _date(Object? value) => energyDate(value is num ? DateTime.fromMillisecondsSinceEpoch(value.toInt()).toLocal() : null);
  Widget _running(EnergyRun run) {
    final duration = Duration(milliseconds: run.elapsedMs);
    String metric(double? value, String unit) => value == null ? '—' : '${value.toStringAsFixed(1).replaceAll('.', ',')} $unit';
    Widget item(String label, String value) => EnergyPanel(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Text(label, style: Theme.of(context).textTheme.bodySmall), const SizedBox(height: 6), Text(value, style: const TextStyle(fontSize: 22, fontWeight: FontWeight.w700))]));
    return Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
      const Center(child: Text('Em execução', style: TextStyle(color: energyAccent, fontWeight: FontWeight.w700))),
      const SizedBox(height: 12), const Center(child: Text('Tempo observado')),
      Center(child: Text('${duration.inMinutes.toString().padLeft(2,'0')}:${(duration.inSeconds % 60).toString().padLeft(2,'0')}', style: const TextStyle(fontSize: 34, fontWeight: FontWeight.w700))),
      Center(child: Text(run.targetMinutes == 0 ? 'Livre · limite de 24 horas' : 'Meta: ${run.targetMinutes} minutos')),
      const SizedBox(height: 12), if (run.targetMinutes > 0) LinearProgressIndicator(value: (run.elapsedMs / (run.targetMinutes * 60000)).clamp(0.0, 1.0).toDouble()),
      const SizedBox(height: 14), EnergyGrid(children: [item('Bateria inicial', '${run.initialPercent ?? '—'}%'), item('Bateria atual', '${run.finalPercent ?? '—'}%'), item('Corrente média', metric(run.meanMa, 'mA')), item('Temperatura máxima', metric(run.maxTemperatureC, '°C'))]),
      const SizedBox(height: 10), Text('Variação: ${run.deltaPercent ?? '—'} p.p.'), const SizedBox(height: 14), const Text('Corrente durante o teste', style: TextStyle(fontWeight: FontWeight.w700)),
      EnergyCurrentChart(points: _points), Wrap(spacing: 16, children: [Text('Mínima: ${metric(run.minimumMa, 'mA')}'), Text('Máxima: ${metric(run.maximumMa, 'mA')}')]),
      const Divider(height: 28), const Text('Monitoramento em segundo plano ativo'), const SizedBox(height: 8),
      OutlinedButton.icon(onPressed: _busy ? null : () => unawaited(_stop()), style: OutlinedButton.styleFrom(foregroundColor: Theme.of(context).colorScheme.error), icon: const Icon(Icons.stop), label: const Text('Finalizar e gerar relatório')),
    ]);
  }
  @override
  Widget build(BuildContext context) => EnergyTheme(child: Scaffold(appBar: UaiSentinelaModuleHeader(title: _activeTest != null ? 'Teste de ${energyKindLabel(_liveRun?.kind ?? _kind)}' : widget.laboratory ? (_finishedTest != null ? 'Relatório do teste' : 'Laboratório de energia') : 'Histórico contínuo', backOnLeft: true, actions: [IconButton(onPressed: _busy ? null : () => unawaited(_load()), icon: const Icon(Icons.refresh))]),
    body: SafeArea(child: ListView(padding: const EdgeInsets.all(16), children: [
      if (_busy && !_loaded) const LinearProgressIndicator(),
      if (_error != null) Text(_error!),
      if (_activeTest != null) ...[
        if (_liveRun != null) _running(_liveRun!) else ...[const Text('Aguardando a primeira leitura do teste…'), OutlinedButton(onPressed: _busy ? null : () => unawaited(_stop()), child: const Text('Finalizar teste'))],
      ] else if (widget.laboratory) ...[
        if (_finishedTest != null) ...[
          const EnergyPanel(child: Column(children: [Icon(Icons.assignment_turned_in_outlined, size: 36, color: energyAccent), SizedBox(height: 10), Text('Teste encerrado', style: TextStyle(fontWeight: FontWeight.w700, fontSize: 19)), SizedBox(height: 5), Text('Consulte as leituras e o motivo de encerramento no relatório.', textAlign: TextAlign.center)])),
          const SizedBox(height: 12),
          if (_tests.any((test) => test['id'] == _finishedTest)) FilledButton.icon(onPressed: () => unawaited(_details(_tests.firstWhere((test) => test['id'] == _finishedTest))), icon: const Icon(Icons.bar_chart), label: const Text('Ver relatório')),
          OutlinedButton.icon(onPressed: () => Navigator.pop(context), icon: const Icon(Icons.arrow_back), label: const Text('Voltar ao laboratório')),
        ] else ...[
          EnergyPanel(child: Row(children: [Icon(energyKindIcon(_kind), color: energyKindColor(_kind), size: 32), const SizedBox(width: 12), Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Text(energyKindLabel(_kind), style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 18)), Text(_minutes == 0 ? 'Livre · limite de 24 horas' : '$_minutes minutos'), if (widget.equipment.isNotEmpty) Text(widget.equipment)]))])),
          if (_active || _watchRequested) ...[const SizedBox(height: 12), const EnergyPanel(child: Text('O monitoramento contínuo está ativo ou solicitado. Nesta versão, pare o serviço antes de iniciar o teste.')), OutlinedButton.icon(onPressed: _busy ? null : () => unawaited(_stop()), icon: const Icon(Icons.stop), label: const Text('Parar monitoramento'))],
          const SizedBox(height: 12), const Text('Pode apagar a tela. Intervalos de leitura dependem do Android.'),
          const SizedBox(height: 12), FilledButton.icon(onPressed: !_loaded || _busy || _active || _watchRequested ? null : () => unawaited(_start()), icon: const Icon(Icons.play_circle_outline), label: const Text('Iniciar teste')),
          TextButton(onPressed: () => Navigator.pop(context), child: const Text('Alterar configuração')),
        ],
      ],
      if (_activeTest == null && !widget.laboratory) ...[
        const SizedBox(height: 14), Text('Testes em segundo plano (${_tests.length})', style: Theme.of(context).textTheme.titleLarge),
        for (final test in _tests) ...[const SizedBox(height: 8), EnergyPanel(onTap: () => unawaited(_details(test)), child: Row(children: [Icon(energyKindIcon(test['kind']?.toString() ?? 'Livre'), color: energyKindColor(test['kind']?.toString() ?? 'Livre')), const SizedBox(width: 10), Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Text(energyKindLabel(test['kind']?.toString() ?? 'Livre'), style: const TextStyle(fontWeight: FontWeight.w700)), Text('${_date(test['startedMs'])} · ${test['reason']}'), if (test['equipment'] != null) Text(test['equipment'].toString())])), const Icon(Icons.chevron_right)]))],
        if (!widget.laboratory) ...[
          const SizedBox(height: 16), Text('Histórico contínuo (${_log.length} leituras)', style: Theme.of(context).textTheme.titleLarge),
          Wrap(spacing: 8, children: [TextButton(onPressed: _busy || _log.isEmpty ? null : () => _export(_log, 'csv'), child: const Text('CSV')), TextButton(onPressed: _busy || _log.isEmpty ? null : () => _export(_log, 'json'), child: const Text('JSON')), TextButton(onPressed: _busy || _log.isEmpty ? null : () => unawaited(_clearLog()), child: const Text('Apagar'))]),
          const Text('Últimas 30 leituras. Armazenamento rotativo de cerca de 256 KiB.'),
          for (final row in _log.reversed.take(30)) ListTile(dense: true, title: Text('${row['levelPercent'] ?? '—'}% · ${row['currentMa'] ?? '—'} mA · ${row['temperatureC'] ?? '—'} °C'), subtitle: Text(_date(row['updatedMs']))),
        ],
      ],
    ]))));
}
