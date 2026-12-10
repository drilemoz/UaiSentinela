import 'dart:async';
import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../../widgets/uaisentinela_ui.dart';
import 'energy_ui.dart';
import 'energy_alert_settings.dart';

import 'battery_snapshot.dart';
import 'battery_snapshot_reader.dart';
import 'background_energy_screen.dart';
import 'battery_watch_tile.dart';
import 'energy_history.dart';
import 'energy_export.dart';
import 'energy_run.dart';
import 'remote_battery_screen.dart';

class MeuCelularScreen extends StatefulWidget {
  const MeuCelularScreen({super.key});

  @override
  State<MeuCelularScreen> createState() => _MeuCelularScreenState();
}

class _MeuCelularScreenState extends State<MeuCelularScreen>
    with WidgetsBindingObserver {
  static const _reader = BatterySnapshotReader();
  BatterySnapshot? _sample;
  Timer? _timer;
  bool _busy = false;
  bool _failed = false;
  bool _foreground = true;
  final _historyStore = EnergyHistory.instance;
  List<Map<String, Object?>> _history = [];
  List<Map<String, Object?>> _nativeHistory = [];
  bool _nativeHistoryBusy = false;
  bool _nativeHistoryError = false;
  static const _channel = MethodChannel('uaisentinela/native');
  List<Map<String, Object?>> get _allHistory => [..._history, ..._nativeHistory]..sort((a,b) => (DateTime.tryParse(b['startedAt']?.toString() ?? '') ?? DateTime.fromMillisecondsSinceEpoch(0)).compareTo(DateTime.tryParse(a['startedAt']?.toString() ?? '') ?? DateTime.fromMillisecondsSinceEpoch(0)));

  Future<void> _loadNativeHistory() async {
    if (!mounted || _nativeHistoryBusy) return;
    setState(() { _nativeHistoryBusy = true; _nativeHistoryError = false; });
    try {
      final active = await _channel.invokeMethod<String>('myPhoneTestStatus');
      final metadata = jsonDecode(await _channel.invokeMethod<String>('myPhoneTestList') ?? '[]') as List;
      final records = <Map<String, Object?>>[];
      for (final test in metadata.whereType<Map<String, dynamic>>()) {
        if (!mounted) return;
        if (test['id'] == active) continue;
        final rows = jsonDecode(await _channel.invokeMethod<String>('myPhoneTestDetails', {'id': test['id']}) ?? '[]') as List;
        EnergyRun? run;
        for (final row in rows.whereType<Map<String, dynamic>>()) {
          if (row['sample'] is! Map) continue;
          final sample = BatterySnapshot.fromMap(Map<Object?, Object?>.from(row['sample'] as Map));
          if (sample.sampledAt == null || sample.number('elapsedMs') == null) continue;
          if (run == null) { run = EnergyRun(test['kind']?.toString() ?? 'Livre', (test['targetMinutes'] as num?)?.toInt() ?? 0, sample, maxGapMs: 30000); }
          else { run.add(sample); }
        }
        final reason = test['reason']?.toString() ?? 'Sem encerramento registrado';
        records.add({
          if (run != null) ...run.report(reason) else ...{
            'kind': test['kind'], 'reason': reason, 'targetMinutes': test['targetMinutes'],
            'startedAt': test['startedMs'] is num ? DateTime.fromMillisecondsSinceEpoch((test['startedMs'] as num).toInt()).toIso8601String() : null,
            'samples': 0,
          },
          if (test['equipment'] != null) 'equipment': test['equipment'],
          'source': 'Segundo plano',
        });
      }
      if (mounted) setState(() => _nativeHistory = records);
    } catch (_) {
      if (mounted) setState(() => _nativeHistoryError = true);
    } finally {
      if (mounted) setState(() => _nativeHistoryBusy = false);
    }
  }
  EnergyRun? _run;
  bool _historyReady = false;
  bool _historyError = false;
  String _kind = 'Solar';
  int _minutes = 30;
  int _section = 0;
  String _filter = 'Todos';
  bool _background = true;
  final _equipment = TextEditingController();
  final List<({int ms, double? ma})> _points = [];
  String _runEquipment = '';

  Map<String, Object?> _report(EnergyRun run, String reason) => {
    ...run.report(reason), if (_runEquipment.isNotEmpty) 'equipment': _runEquipment,
  };

  void _sectionTo(int section) {
    setState(() => _section = section);
    if (section == 2) unawaited(_loadNativeHistory());
  }
  Future<void> _openBackground({bool laboratory = false}) async {
    await Navigator.of(context).push<void>(MaterialPageRoute<void>(builder: (_) => BackgroundEnergyScreen(initialKind: _kind, initialMinutes: _minutes, laboratory: laboratory, equipment: _equipment.text.trim())));
    if (mounted) {
      unawaited(_refresh());
      if (_section == 2) unawaited(_loadNativeHistory());
    }
  }
  int _lastCheckpointMs = 0;

  Future<void> _loadHistory() async {
    try {
      final records = await _historyStore.load();
      if (!mounted) return;
      setState(() {
        _history = records;
        _historyReady = true;
        _historyError = false;
      });
    } catch (_) {
      if (mounted) setState(() => _historyError = true);
    }
  }

  Future<void> _persist() async {
    try {
      final active = _run;
      await _historyStore.save([
        if (active != null) _report(active, 'Em andamento'),
        ..._history,
      ]);
      if (mounted && _historyError) setState(() => _historyError = false);
    } catch (_) {
      if (mounted) setState(() => _historyError = true);
    }
  }

  String? get _startBlock {
    if (!_historyReady) return 'Aguardando histórico.';
    final sample = _sample;
    if (_failed || sample == null || sample.percent == null || sample.sampledAt == null ||
        sample.number('elapsedMs') == null) {
      return 'Aguardando leitura válida.';
    }
    final age = DateTime.now().difference(sample.sampledAt!).inMilliseconds;
    if (age < 0 || age > 10000) return 'Aguardando leitura atual.';
    final plugged = sample.number('pluggedCode');
    if ((_kind == 'Solar' || _kind == 'Elétrico' || _kind == 'Power Bank') && (plugged == null || plugged <= 0)) {
      return 'Conecte a fonte de energia para este teste.';
    }
    if (_kind == 'Descarga' && plugged != 0) return 'Desconecte a fonte de energia.';
    return null;
  }

  void _beginRun() {
    final sample = _sample;
    if (_startBlock != null || _run != null || sample == null) return;
    setState(() {
      _run = EnergyRun(_kind, _minutes, sample);
      _runEquipment = _equipment.text.trim();
      _points.clear();
      _points.add((ms: 0, ma: sample.currentMa));
      _lastCheckpointMs = 0;
    });
    unawaited(_persist());
  }

  void _finishRun(String reason, {bool rebuild = true}) {
    final run = _run;
    if (run == null) return;
    void finish() {
      _history = [_report(run, reason), ..._history].take(80).toList();
      _run = null;
    }
    if (mounted && rebuild) {
      setState(finish);
    } else {
      finish();
    }
    unawaited(_persist());
  }

  void _record(BatterySnapshot sample) {
    final run = _run;
    if (run == null || !run.add(sample)) return;
    _points.add((ms: run.elapsedMs, ma: sample.currentMa));
    if (_points.length > 2400) _points.removeAt(0);
    if (run.complete) {
      _finishRun('Tempo concluído', rebuild: false);
    } else if (run.elapsedMs - _lastCheckpointMs >= 15000) {
      _lastCheckpointMs = run.elapsedMs;
      unawaited(_persist());
    }
  }

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    unawaited(_loadHistory());
    _foreground = WidgetsBinding.instance.lifecycleState == null ||
        WidgetsBinding.instance.lifecycleState == AppLifecycleState.resumed;
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted && _foreground) _start();
    });
  }

  void _start() {
    _timer?.cancel();
    unawaited(_refresh());
    _timer = Timer.periodic(const Duration(seconds: 3), (_) {
      unawaited(_refresh());
    });
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    _foreground = state == AppLifecycleState.resumed;
    if (_foreground) {
      _start();
    } else {
      _timer?.cancel();
      _finishRun('Interrompido: aplicativo em segundo plano');
    }
  }

  Future<void> _refresh() async {
    if (!mounted || !_foreground || _busy || ModalRoute.of(context)?.isCurrent != true) {
      if (mounted && ModalRoute.of(context)?.isCurrent != true) {
        _finishRun('Interrompido: tela não visível');
      }
      return;
    }
    _busy = true;
    try {
      final sample = await _reader.read();
      if (!mounted) return;
      if (sample == null) {
        setState(() => _failed = true);
      } else {
        setState(() {
          _sample = sample;
          _failed = false;
          if (_foreground && ModalRoute.of(context)?.isCurrent == true) _record(_sample!);
        });
      }
    } catch (_) {
      if (mounted) setState(() => _failed = true);
    } finally {
      _busy = false;
    }
  }

  @override
  void dispose() {
    _timer?.cancel();
    _equipment.dispose();
    _finishRun('Interrompido: tela fechada', rebuild: false);
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  String _value(double? value, String unit, {int digits = 1, bool signed = false}) {
    if (value == null) return '—';
    final sign = signed && value > 0 ? '+' : '';
    return '$sign${value.toStringAsFixed(digits).replaceAll('.', ',')} $unit';
  }

  Widget _metric(String title, String value, IconData icon, {Color? color, String? subtitle}) => EnergyPanel(child: Column(
    crossAxisAlignment: CrossAxisAlignment.start, children: [
      Row(children: [Icon(icon, size: 18, color: Theme.of(context).colorScheme.onSurfaceVariant), const SizedBox(width: 7), Expanded(child: Text(title, style: Theme.of(context).textTheme.bodySmall))]),
      const SizedBox(height: 8), Text(value, style: TextStyle(fontSize: 21, fontWeight: FontWeight.w700, color: color)),
      if (subtitle != null) ...[const SizedBox(height: 4), Text(subtitle, style: TextStyle(fontSize: 12, color: Theme.of(context).colorScheme.primary))],
    ],
  ));

  String _duration(Object? milliseconds) {
    if (milliseconds is! num) return '—';
    final seconds = milliseconds.toInt() ~/ 1000;
    return seconds < 60 ? '$seconds s' : seconds % 60 == 0 ? '${seconds ~/ 60} min' : '${seconds ~/ 60} min ${seconds % 60} s';
  }

  String _reportValue(Map<String, Object?> report, String key, String unit, {bool signed = false}) {
    final value = report[key];
    return _value(value is num ? value.toDouble() : null, unit, signed: signed);
  }

  Widget _reportDetails(Map<String, Object?> report) {
    final total = report['durationMs'] as num? ?? 0;
    final valid = report['validCurrentMs'] as num? ?? 0;
    final coverage = total > 0 ? (valid * 100 / total).toStringAsFixed(0) : '—';
    final forecast = report['forecastMinutes'];
    return Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
      Text('Duração: ${_duration(total)} · ${report['samples']} leituras'),
      Text('Bateria: ${report['initialPercent'] ?? '—'}% → ${report['finalPercent'] ?? '—'}%'),
      Text('Variação: ${_reportValue(report, 'deltaPercent', 'p.p.', signed: true)}'),
      Text('Corrente média: ${_reportValue(report, 'meanMa', 'mA', signed: true)}'),
      Text('Mínima: ${_reportValue(report, 'minimumMa', 'mA', signed: true)}'),
      Text('Máxima: ${_reportValue(report, 'maximumMa', 'mA', signed: true)}'),
      Text('Temperatura média: ${_reportValue(report, 'meanTemperatureC', '°C')}'),
      Text('Temperatura máxima: ${_reportValue(report, 'maxTemperatureC', '°C')}'),
      Text('Cobertura de corrente: $coverage%'),
      Text(forecast is int ? 'Previsão pela tendência: $forecast min' : 'Previsão indisponível (evidência insuficiente)'),
    ]);
  }

  Future<void> _exportReports(String format) async {
    try { await EnergyExport.share(_allHistory.map((row) => Map<String, dynamic>.from(row)).toList(), format, reports: true); }
    catch (_) { if (mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Não foi possível exportar os testes.'))); }
  }

  Widget _heading(String title) => Padding(padding: const EdgeInsets.only(top: 15, bottom: 8), child: Text(title, style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700)));

  Widget _shortcut(String label, IconData icon, VoidCallback action) => EnergyPanel(onTap: action, child: Column(children: [Icon(icon, size: 28), const SizedBox(height: 8), Text(label, textAlign: TextAlign.center, style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 16))]));

  Widget _dashboard() {
    final sample = _sample;
    final percent = sample?.percent;
    final sampledAt = sample?.sampledAt;
    final estimate = _failed ? 'Previsão indisponível' : sample?.estimateLabel ?? 'Previsão indisponível';
    final separator = estimate.indexOf(': ');
    final estimateValue = separator < 0 ? estimate : estimate.substring(separator + 2);
    final estimateCaption = separator < 0 ? 'Estimativa do aparelho' : 'Previsão ${estimate.substring(0, separator).toLowerCase()}';
    return Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
      Text(sample?.label('device') ?? 'Este aparelho', style: Theme.of(context).textTheme.bodyMedium),
      const SizedBox(height: 12),
      if (_failed) const Text('Leitura indisponível. Últimos valores não são atuais.'),
      if (sample == null && !_failed) const LinearProgressIndicator(),
      EnergyPanel(child: Row(children: [
        SizedBox(width: 100, height: 100, child: Stack(alignment: Alignment.center, children: [
          SizedBox.expand(child: CircularProgressIndicator(value: percent == null ? 0 : percent / 100, strokeWidth: 8, strokeCap: StrokeCap.round, color: energyAccent, backgroundColor: Theme.of(context).colorScheme.surfaceContainerHighest)),
          Column(mainAxisSize: MainAxisSize.min, children: [Text(percent == null ? '—' : '$percent%', style: const TextStyle(fontSize: 26, fontWeight: FontWeight.w700)), if ((sample?.currentMa ?? 0) > 0) const Icon(Icons.bolt, color: energyAccent, size: 23)]),
        ])), const SizedBox(width: 18), Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Text(sample?.label('state') ?? 'Estado indisponível', style: const TextStyle(color: energyAccent, fontWeight: FontWeight.w700, fontSize: 16)),
          const SizedBox(height: 7),
          Text(estimateValue, style: const TextStyle(fontSize: 20, fontWeight: FontWeight.w700)),
          const SizedBox(height: 4), Text(estimateCaption, style: const TextStyle(fontSize: 12)),
          const SizedBox(height: 4), Text('Fonte: ${sample?.label('powerSource') ?? '—'}'),
        ])),
      ])),
      const SizedBox(height: 8), EnergyGrid(children: [
        _metric('Corrente líquida', _value(sample?.currentMa, 'mA', digits: 0, signed: true), Icons.electric_bolt_rounded),
        _metric('Potência líquida', _value(sample?.powerW, 'W', digits: 2, signed: true), Icons.bolt_rounded),
        _metric('Temperatura', _value(sample?.temperatureC, '°C'), Icons.thermostat_rounded, color: (sample?.temperatureC ?? 0) >= 39 ? const Color(0xffa64c20) : null),
        _metric('Tensão', _value(sample?.voltageV, 'V', digits: 3), Icons.speed_rounded),
      ]),
      const SizedBox(height: 8), const BatteryWatchTile(), const SizedBox(height: 8),
      EnergyGrid(children: [
        _shortcut('Laboratório', Icons.science_outlined, () => _sectionTo(1)),
        _shortcut('Histórico', Icons.bar_chart_rounded, () => _sectionTo(2)),
        _shortcut('Dispositivos', Icons.smartphone, () => Navigator.of(context).push<void>(MaterialPageRoute<void>(builder: (_) => const RemoteBatteryScreen()))),
        _shortcut('Alertas', Icons.notifications_active_outlined, () => EnergyAlertSettings.edit(context)),
      ]),
      const SizedBox(height: 12), Row(children: [Expanded(child: Text('Última leitura: ${sampledAt == null ? '—' : energyDate(sampledAt).split(' · ').last}', style: Theme.of(context).textTheme.bodySmall)), TextButton.icon(onPressed: () => unawaited(_refresh()), icon: const Icon(Icons.refresh, size: 16), label: const Text('Atualizar'))]),
    ]);
  }

  void _technicalInfo() {
    final sample = _sample;
    showDialog<void>(context: context, builder: (context) => AlertDialog(scrollable: true, title: const Text('Informações da leitura'), content: Column(crossAxisAlignment: CrossAxisAlignment.start, mainAxisSize: MainAxisSize.min, children: [
      Text('Origem: ${sample?.currentSource ?? 'Indisponível'}'),
      Text('Média do hardware: ${_value(sample?.number('averageMa'), 'mA', digits: 0, signed: true)}'),
      Text('Média pelo contador: ${_value(sample?.number('counterMeanMa'), 'mA', digits: 0, signed: true)}'),
      if (sample?.label('currentWarning') != null) Text(sample!.label('currentWarning')!),
      const SizedBox(height: 8), const Text('A potência indicada é líquida na bateria, não a geração do painel solar. A leitura depende dos sensores do fabricante.'),
    ]), actions: [TextButton(onPressed: () => Navigator.pop(context), child: const Text('Fechar'))]));
  }

  Widget _lab() {
    final run = _run;
    if (run != null) return _running(run);
    final startBlock = _startBlock;
    return Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
      const Text('Selecione o tipo de teste'), const SizedBox(height: 12),
      EnergyKindPicker(kind: _kind, onChanged: (value) => setState(() => _kind = value)),
      _heading('Duração do teste'), EnergyDurationPicker(minutes: _minutes, onChanged: (value) => setState(() => _minutes = value)),
      const SizedBox(height: 12), EnergyPanel(padding: EdgeInsets.zero, child: SwitchListTile(secondary: const Icon(Icons.nightlight_outlined), title: const Text('Permitir tela apagada', style: TextStyle(fontWeight: FontWeight.w700)), subtitle: const Text('Continuar em segundo plano'), value: _background, onChanged: (value) => setState(() => _background = value))),
      if (!_background) ...[const SizedBox(height: 10), const Text('Teste local: mantenha esta tela aberta.')],
      _heading('Identificação do equipamento'), TextField(controller: _equipment, maxLength: 80, decoration: InputDecoration(hintText: _kind == 'Power Bank' ? 'Ex.: Power Bank 20.000 mAh' : 'Nome ou modelo (opcional)', counterText: '')),
      const SizedBox(height: 14), FilledButton.icon(onPressed: _background ? () => unawaited(_openBackground(laboratory: true)) : startBlock == null ? _beginRun : null, icon: const Icon(Icons.play_circle_outline), label: const Text('Iniciar teste')),
      if (!_background && startBlock != null) Text(startBlock),
      if (_historyError) TextButton(onPressed: () => unawaited(_historyReady ? _persist() : _loadHistory()), child: const Text('Tentar acessar histórico novamente')),
    ]);
  }

  Widget _running(EnergyRun run) {
    final duration = Duration(milliseconds: run.elapsedMs);
    final timer = '${duration.inHours > 0 ? '${duration.inHours}:' : ''}${(duration.inMinutes % 60).toString().padLeft(2, '0')}:${(duration.inSeconds % 60).toString().padLeft(2, '0')}';
    return Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
      const Center(child: Text('Em execução', style: TextStyle(color: energyAccent, fontWeight: FontWeight.w700))),
      const SizedBox(height: 16), const Center(child: Text('Tempo decorrido')),
      Center(child: Text(timer, style: const TextStyle(fontSize: 34, fontWeight: FontWeight.w700))),
      Center(child: Text(run.targetMinutes == 0 ? 'Sem limite de duração' : 'Meta: ${run.targetMinutes} minutos')),
      const SizedBox(height: 12), if (run.targetMinutes > 0) LinearProgressIndicator(value: (run.elapsedMs / (run.targetMinutes * 60000)).clamp(0.0, 1.0).toDouble()),
      const SizedBox(height: 16), EnergyGrid(children: [
        _metric('Bateria inicial', '${run.initialPercent ?? '—'}%', Icons.battery_std),
        _metric('Bateria atual', '${run.finalPercent ?? '—'}%', Icons.battery_charging_full, subtitle: _value(run.deltaPercent?.toDouble(), 'p.p.', digits: 0, signed: true)),
        _metric('Corrente média', _value(run.meanMa, 'mA', digits: 0, signed: true), Icons.bolt),
        _metric('Temperatura máxima', _value(run.maxTemperatureC, '°C'), Icons.thermostat),
      ]),
      const SizedBox(height: 8),
      _heading('Corrente durante o teste'), EnergyCurrentChart(points: List.of(_points)),
      const SizedBox(height: 8), Wrap(spacing: 16, children: [Text('Mínima: ${_value(run.minimumMa, 'mA', digits: 0)}'), Text('Máxima: ${_value(run.maximumMa, 'mA', digits: 0)}')]),
      const Divider(height: 30), const Text('Teste local · mantenha esta tela aberta.'), const SizedBox(height: 12),
      OutlinedButton.icon(style: OutlinedButton.styleFrom(foregroundColor: Theme.of(context).colorScheme.error), onPressed: () { _finishRun('Finalizado manualmente'); _sectionTo(2); }, icon: const Icon(Icons.stop), label: const Text('Finalizar e gerar relatório')),
    ]);
  }

  Widget _historyPage() => Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
    Wrap(spacing: 5, runSpacing: 3, children: [for (final kind in ['Todos', 'Solar', 'Power Bank', 'Elétrico', 'Descarga', 'Livre']) ChoiceChip(label: Text(kind == 'Elétrico' ? 'Carregador' : kind), selected: _filter == kind, showCheckmark: false, onSelected: (_) => setState(() => _filter = kind))]),
    const SizedBox(height: 12),
    if (!_historyReady && !_historyError) const LinearProgressIndicator(),
    if (_historyError) TextButton(onPressed: () => unawaited(_loadHistory()), child: const Text('Tentar novamente')),
    if (_nativeHistoryBusy) const LinearProgressIndicator(),
    if (_nativeHistoryError) TextButton(onPressed: () => unawaited(_loadNativeHistory()), child: const Text('Tentar carregar testes em segundo plano')),
    if (_historyReady && !_nativeHistoryBusy && !_allHistory.any((r) => _filter == 'Todos' || r['kind'] == _filter)) const EnergyPanel(child: Center(child: Text('Nenhum teste registrado neste filtro.'))),
    for (final report in _allHistory.where((r) => _filter == 'Todos' || r['kind'] == _filter)) ...[
      _historyCard(report), const SizedBox(height: 8),
    ],
    const SizedBox(height: 8), OutlinedButton.icon(onPressed: () => unawaited(_openBackground()), icon: const Icon(Icons.history), label: const Text('Histórico contínuo e testes em segundo plano')),
  ]);

  Widget _historyCard(Map<String, Object?> report) {
    final kind = report['kind']?.toString() ?? 'Livre';
    final reason = report['reason']?.toString() ?? 'Indisponível';
    final done = reason == 'Tempo concluído' || reason == 'Finalizado manualmente';
    final date = DateTime.tryParse(report['startedAt']?.toString() ?? '')?.toLocal();
    Widget stat(String label, String value) => Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Text(label, style: Theme.of(context).textTheme.bodySmall), const SizedBox(height: 5), Text(value, style: const TextStyle(fontWeight: FontWeight.w700))]));
    return EnergyPanel(onTap: () => showDialog<void>(context: context, builder: (context) => AlertDialog(scrollable: true, title: Text(energyKindLabel(kind)), content: _reportDetails(report), actions: [TextButton(onPressed: () => Navigator.pop(context), child: const Text('Fechar'))])), child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
      Row(children: [Icon(energyKindIcon(kind), size: 28, color: energyKindColor(kind)), const SizedBox(width: 10), Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Text(energyKindLabel(kind), style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w700)), Text(energyDate(date), style: Theme.of(context).textTheme.bodySmall)])), const Icon(Icons.chevron_right)]),
      if (report['equipment'] != null) Text(report['equipment'].toString()),
      if (report['source'] != null) Text(report['source'].toString(), style: Theme.of(context).textTheme.bodySmall),
      const SizedBox(height: 14), Row(crossAxisAlignment: CrossAxisAlignment.start, children: [stat('Duração', _duration(report['durationMs'])), stat('Variação', _reportValue(report, 'deltaPercent', 'p.p.', signed: true)), stat('Corrente média', _reportValue(report, 'meanMa', 'mA', signed: true))]),
      const SizedBox(height: 12), Text(done ? 'Concluído' : reason, style: TextStyle(color: done ? energyAccent : Theme.of(context).colorScheme.error)),
    ]));
  }

  @override
  Widget build(BuildContext context) {
    final title = _section == 0 ? 'Central de Energia' : _section == 2 ? 'Histórico de energia' : _run == null ? 'Laboratório de energia' : 'Teste de ${energyKindLabel(_run!.kind)}';
    return EnergyTheme(child: PopScope(canPop: _section == 0, onPopInvokedWithResult: (didPop, result) {
      if (!didPop && _section != 0) { _finishRun('Interrompido: tela fechada'); _sectionTo(0); }
    }, child: Scaffold(
      appBar: UaiSentinelaModuleHeader(title: title, backOnLeft: true, onBack: () { if (_section == 0) { Navigator.maybePop(context); } else { _finishRun('Interrompido: tela fechada'); _sectionTo(0); } }, actions: [
        if (_section == 0) IconButton(onPressed: _technicalInfo, tooltip: 'Informações técnicas', icon: const Icon(Icons.info_outline)),
        if (_section == 0) IconButton(onPressed: () => EnergyAlertSettings.edit(context), tooltip: 'Alertas', icon: const Icon(Icons.settings_outlined)),
        if (_section == 1 && _run == null) IconButton(onPressed: () => _sectionTo(2), tooltip: 'Histórico', icon: const Icon(Icons.history)),
        if (_section == 2) PopupMenuButton<String>(enabled: _allHistory.isNotEmpty && !_nativeHistoryBusy, icon: const Icon(Icons.download_outlined), tooltip: 'Exportar testes', onSelected: (format) => unawaited(format == 'csv' ? _exportReports('csv') : _exportReports('json')), itemBuilder: (_) => const [PopupMenuItem(value: 'csv', child: Text('Exportar CSV')), PopupMenuItem(value: 'json', child: Text('Exportar JSON'))]),
      ]),
      body: SafeArea(child: Center(child: ConstrainedBox(constraints: const BoxConstraints(maxWidth: 580), child: ListView(key: ValueKey(_section), padding: const EdgeInsets.all(16), children: [_section == 0 ? _dashboard() : _section == 1 ? _lab() : _historyPage()])))),
    )));
  }
}
