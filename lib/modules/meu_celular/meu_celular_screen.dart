import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import 'battery_snapshot.dart';

class MeuCelularScreen extends StatefulWidget {
  const MeuCelularScreen({super.key});

  @override
  State<MeuCelularScreen> createState() => _MeuCelularScreenState();
}

class _MeuCelularScreenState extends State<MeuCelularScreen>
    with WidgetsBindingObserver {
  static const _channel = MethodChannel('uaisentinela/native');
  BatterySnapshot? _sample;
  Timer? _timer;
  bool _busy = false;
  bool _failed = false;
  bool _foreground = true;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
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
    }
  }

  Future<void> _refresh() async {
    if (!mounted || !_foreground || _busy || ModalRoute.of(context)?.isCurrent != true) return;
    _busy = true;
    try {
      final raw = await _channel.invokeMapMethod<Object?, Object?>('myPhoneBattery');
      if (!mounted) return;
      if (raw == null) {
        setState(() => _failed = true);
      } else {
        setState(() {
          _sample = BatterySnapshot.fromMap(raw);
          _failed = false;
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
          padding: const EdgeInsets.all(12),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(icon, size: 22),
              const SizedBox(height: 6),
              Text(title, style: Theme.of(context).textTheme.bodySmall),
              FittedBox(fit: BoxFit.scaleDown, alignment: Alignment.centerLeft,
                child: Text(value, style: Theme.of(context).textTheme.titleLarge)),
            ],
          ),
        ),
      );

  @override
  Widget build(BuildContext context) {
    final sample = _sample;
    final percent = sample?.percent;
    final warning = sample?.label('currentWarning');
    final sampledAt = sample?.sampledAt;
    return Scaffold(
      appBar: AppBar(title: const Text('Meu celular'), actions: [
        IconButton(onPressed: () => unawaited(_refresh()),
          tooltip: 'Atualizar bateria', icon: const Icon(Icons.refresh_rounded)),
      ]),
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 760),
            child: ListView(
              padding: const EdgeInsets.all(12),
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
                  ],
                ))),
                const SizedBox(height: 8),
                LayoutBuilder(builder: (context, constraints) => GridView.count(
                  shrinkWrap: true, physics: const NeverScrollableScrollPhysics(),
                  crossAxisCount: constraints.maxWidth >= 520 ? 4 : 2,
                  mainAxisExtent: 110, crossAxisSpacing: 8, mainAxisSpacing: 8,
                  children: [
                    _metric('Corrente líquida', _value(sample?.currentMa, 'mA', digits: 0, signed: true), Icons.electric_bolt_rounded),
                    _metric('Potência líquida', _value(sample?.powerW, 'W', digits: 2, signed: true), Icons.bolt_rounded),
                    _metric('Tensão', _value(sample?.voltageV, 'V', digits: 3), Icons.speed_rounded),
                    _metric('Temperatura', _value(sample?.temperatureC, '°C'), Icons.thermostat_rounded),
                  ],
                )),
                const SizedBox(height: 12),
                Text('Origem: ${sample?.currentSource ?? 'Indisponível'}'),
                Text('Média do hardware: ${_value(sample?.number('averageMa'), 'mA', digits: 0, signed: true)}'),
                Text('Média pelo contador: ${_value(sample?.number('counterMeanMa'), 'mA', digits: 0, signed: true)}'),
                if (warning != null) Padding(padding: const EdgeInsets.symmetric(vertical: 8), child: Text(warning)),
                if (sampledAt != null) Text('Última leitura: ${TimeOfDay.fromDateTime(sampledAt).format(context)}'),
                const SizedBox(height: 12),
                const Text('A potência indicada é a potência líquida na bateria, não a geração do painel solar. A leitura depende dos sensores do fabricante.'),
                const Divider(height: 28),
                const ListTile(contentPadding: EdgeInsets.zero, leading: Icon(Icons.devices_other_rounded),
                  title: Text('Outros aparelhos'),
                  subtitle: Text('Pareamento, histórico e localização serão integrados nas próximas etapas.')),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
