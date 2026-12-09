import 'dart:async';

import 'package:flutter/material.dart';

import '../../widgets/uaisentinela_ui.dart';
import '../../core/uaisentinela_design.dart';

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
  EnergyRun? _run;
  bool _historyReady = false;
  bool _historyError = false;
  String _kind = 'Solar';
  int _minutes = 15;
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
        if (active != null) active.report('Em andamento'),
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
    if ((_kind == 'Solar' || _kind == 'Elétrico') && (plugged == null || plugged <= 0)) {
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
      _lastCheckpointMs = 0;
    });
    unawaited(_persist());
  }

  void _finishRun(String reason, {bool rebuild = true}) {
    final run = _run;
    if (run == null) return;
    void finish() {
      _history = [run.report(reason), ..._history].take(80).toList();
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
    _finishRun('Interrompido: tela fechada', rebuild: false);
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  String _value(double? value, String unit, {int digits = 1, bool signed = false}) {
    if (value == null) return '—';
    final sign = signed && value > 0 ? '+' : '';
    return '$sign${value.toStringAsFixed(digits).replaceAll('.', ',')} $unit';
  }

  Widget _metric(String title, String value, IconData icon) => Card(
        margin: EdgeInsets.zero,
        child: Padding(
          padding: const EdgeInsets.all(UaiSentinelaSpacing.md),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(icon, size: 22),
              const SizedBox(height: 6),
              Text(title, style: Theme.of(context).textTheme.bodySmall),
              Text(value, style: Theme.of(context).textTheme.titleLarge),
            ],
          ),
        ),
      );

  String _duration(Object? milliseconds) {
    final seconds = (milliseconds is num ? milliseconds.toInt() : 0) ~/ 1000;
    return '${seconds ~/ 60} min ${seconds % 60} s';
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
    try { await EnergyExport.share(_history.map((row) => Map<String, dynamic>.from(row)).toList(), format, reports: true); }
    catch (_) { if (mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Não foi possível exportar os testes.'))); }
  }

  Widget _lab() {
    final run = _run;
    final startBlock = _startBlock;
    return Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
      Text('Laboratório de energia', style: Theme.of(context).textTheme.titleLarge),
      const Text('Teste local com a tela aberta. A potência medida é líquida na bateria, não a geração solar.'),
      if (_historyError) ...[
        const Text('Não foi possível acessar ou salvar o histórico.'),
        TextButton(onPressed: () => unawaited(_historyReady ? _persist() : _loadHistory()), child: const Text('Tentar novamente')),
      ],
      if (run == null) ...[
        Wrap(spacing: 12, runSpacing: 8, crossAxisAlignment: WrapCrossAlignment.center, children: [
          DropdownButton<String>(value: _kind, items: const ['Solar', 'Elétrico', 'Descarga', 'Livre']
              .map((value) => DropdownMenuItem(value: value, child: Text(value))).toList(),
              onChanged: (value) { if (value != null) setState(() => _kind = value); }),
          DropdownButton<int>(value: _minutes, items: const [5, 6, 8, 10, 15, 20, 25, 30]
              .map((value) => DropdownMenuItem(value: value, child: Text('$value min'))).toList(),
              onChanged: (value) { if (value != null) setState(() => _minutes = value); }),
          FilledButton.icon(onPressed: startBlock == null ? _beginRun : null,
            icon: const Icon(Icons.play_arrow), label: const Text('Iniciar teste')),
        ]),
        if (startBlock != null) Text(startBlock),
      ] else ...[
        Text('${run.kind} · ${run.targetMinutes} min'),
        LinearProgressIndicator(value: (run.elapsedMs / (run.targetMinutes * 60000)).clamp(0.0, 1.0).toDouble()),
        _reportDetails(run.report('Em andamento')),
        OutlinedButton.icon(onPressed: () => _finishRun('Finalizado manualmente'),
          icon: const Icon(Icons.stop), label: const Text('Finalizar teste')),
      ],
      const Divider(height: 28),
      Text('Histórico de testes', style: Theme.of(context).textTheme.titleLarge),
      if (!_historyReady && !_historyError) const LinearProgressIndicator(),
      if (_historyReady && _history.isEmpty) const Text('Nenhum teste registrado.'),
      if (_history.isNotEmpty) Wrap(spacing: 8, children: [
        TextButton(onPressed: () => unawaited(_exportReports('csv')), child: const Text('Exportar CSV')),
        TextButton(onPressed: () => unawaited(_exportReports('json')), child: const Text('Exportar JSON')),
      ]),
      ..._history.map((report) {
        final date = DateTime.tryParse(report['startedAt']?.toString() ?? '')?.toLocal();
        final dateLabel = date == null ? 'Data indisponível' :
            '${MaterialLocalizations.of(context).formatShortDate(date)} ${TimeOfDay.fromDateTime(date).format(context)}';
        return ExpansionTile(
          tilePadding: EdgeInsets.zero,
          title: Text('${report['kind']} · ${_duration(report['durationMs'])}'),
          subtitle: Text('$dateLabel · ${report['reason']}'),
          children: [Padding(padding: const EdgeInsets.only(bottom: 12), child: _reportDetails(report))],
        );
      }),
    ]);
  }

  @override
  Widget build(BuildContext context) {
    final sample = _sample;
    final percent = sample?.percent;
    final warning = sample?.label('currentWarning');
    final sampledAt = sample?.sampledAt;
    return Scaffold(
      appBar: UaiSentinelaModuleHeader(title: 'Meu celular', actions: [
        IconButton(onPressed: () => unawaited(_refresh()),
          tooltip: 'Atualizar bateria', icon: const Icon(Icons.refresh_rounded)),
      ]),
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 760),
            child: ListView(
              padding: const EdgeInsets.all(UaiSentinelaSpacing.md),
              children: [
                ListTile(contentPadding: EdgeInsets.zero,
                  leading: const Icon(Icons.smartphone_rounded),
                  title: const Text('Este aparelho'),
                  subtitle: Text(sample?.label('device') ?? 'Monitoramento local')),
                if (_failed)
                  const Padding(padding: EdgeInsets.only(bottom: 12),
                    child: Text('Leitura indisponível. Os últimos valores, se exibidos, não são atuais.')),
                if (sample == null && !_failed) const LinearProgressIndicator(),
                Card(child: Padding(padding: const EdgeInsets.all(16), child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(percent == null ? '—' : '$percent%', style: Theme.of(context).textTheme.headlineLarge),
                    const SizedBox(height: 8),
                    if (percent != null) LinearProgressIndicator(value: percent / 100),
                    const SizedBox(height: 8),
                    Text('${sample?.label('state') ?? 'Estado indisponível'} · ${sample?.label('powerSource') ?? 'Fonte não identificada'}'),
                    Text(sample?.direction ?? 'Corrente indisponível'),
                    Text(_failed ? 'Previsão indisponível' : sample?.estimateLabel ?? 'Previsão indisponível'),
                  ],
                ))),
                const SizedBox(height: 8),
                LayoutBuilder(builder: (context, constraints) {
                  final scale = MediaQuery.textScalerOf(context).scale(14) / 14;
                  const gap = UaiSentinelaSpacing.sm;
                  final columns = ((constraints.maxWidth + gap) / (145 * scale + gap)).floor().clamp(1, 4).toInt();
                  final width = (constraints.maxWidth - (columns - 1) * gap) / columns;
                  final metrics = <Widget>[
                    _metric('Corrente líquida', _value(sample?.currentMa, 'mA', digits: 0, signed: true), Icons.electric_bolt_rounded),
                    _metric('Potência líquida', _value(sample?.powerW, 'W', digits: 2, signed: true), Icons.bolt_rounded),
                    _metric('Tensão', _value(sample?.voltageV, 'V', digits: 3), Icons.speed_rounded),
                    _metric('Temperatura', _value(sample?.temperatureC, '°C'), Icons.thermostat_rounded),
                  ];
                  return Wrap(spacing: gap, runSpacing: gap, children: [
                    for (final metric in metrics) SizedBox(width: width, child: metric),
                  ]);
                }),
                const SizedBox(height: 12),
                Text('Origem: ${sample?.currentSource ?? 'Indisponível'}'),
                Text('Média do hardware: ${_value(sample?.number('averageMa'), 'mA', digits: 0, signed: true)}'),
                Text('Média pelo contador: ${_value(sample?.number('counterMeanMa'), 'mA', digits: 0, signed: true)}'),
                if (warning != null) Padding(padding: const EdgeInsets.symmetric(vertical: 8), child: Text(warning)),
                if (sampledAt != null) Text('Última leitura: ${TimeOfDay.fromDateTime(sampledAt).format(context)}'),
                const SizedBox(height: 12),
                const Text('A potência indicada é a potência líquida na bateria, não a geração do painel solar. A leitura depende dos sensores do fabricante.'),
                const Divider(height: 28),
                const BatteryWatchTile(),
                ListTile(contentPadding: EdgeInsets.zero, leading: const Icon(Icons.battery_saver_outlined),
                  title: const Text('Histórico contínuo e testes em segundo plano'),
                  subtitle: const Text('Registros locais e testes com a tela apagada'),
                  trailing: const Icon(Icons.chevron_right), onTap: () {
                    _finishRun('Interrompido: tela não visível');
                    Navigator.of(context).push<void>(MaterialPageRoute<void>(builder: (_) => const BackgroundEnergyScreen()));
                  }),
                const Divider(height: 28),
                _lab(),
                const Divider(height: 28),
                ListTile(contentPadding: EdgeInsets.zero, leading: const Icon(Icons.devices_other_rounded),
                  title: const Text('Outros aparelhos'),
                  subtitle: const Text('Compartilhar ou monitorar bateria na rede local'),
                  trailing: const Icon(Icons.chevron_right),
                  onTap: () {
                    _finishRun('Interrompido: tela não visível');
                    Navigator.of(context).push<void>(MaterialPageRoute<void>(builder: (_) => const RemoteBatteryScreen()));
                  }),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
