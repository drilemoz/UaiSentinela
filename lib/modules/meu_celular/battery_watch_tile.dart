import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'energy_ui.dart';

/// Native Android foreground service; this widget only controls it.
class BatteryWatchTile extends StatefulWidget {
  const BatteryWatchTile({super.key});

  @override
  State<BatteryWatchTile> createState() => _BatteryWatchTileState();
}

class _BatteryWatchTileState extends State<BatteryWatchTile> with WidgetsBindingObserver {
  static const _channel = MethodChannel('uaisentinela/native');
  bool? _active;
  bool _requested = false, _testActive = false, _restricted = false, _notifications = true;
  bool _busy = false;
  String? _error;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _resume();
  }

  void _resume() {
    _timer?.cancel();
    unawaited(_refresh());
    _timer = Timer.periodic(const Duration(seconds: 3), (_) => unawaited(_refresh()));
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      _resume();
    } else {
      _timer?.cancel();
    }
  }

  Future<void> _refresh() async {
    if (_busy) return;
    try {
      final details = await _channel.invokeMapMethod<String, dynamic>('myPhoneWatchDetails');
      if (mounted && !_busy) {
        setState(() {
          _active = details?['active'] as bool?;
          _requested = details?['requested'] == true;
          _testActive = details?['testActive'] == true;
          _restricted = details?['restricted'] == true;
          _notifications = details?['notifications'] == true;
        });
      }
    } catch (_) {
      if (mounted && !_busy) setState(() => _active = null);
    }
  }

  Future<void> _toggle(bool starting) async {
    if (_busy || _active == null || _testActive) return;
    setState(() { _busy = true; _error = null; });
    try {
      if (starting) {
        final accepted = await showDialog<bool>(context: context, builder: (context) => AlertDialog(
          scrollable: true,
          title: const Text('Monitorar este aparelho?'),
          content: const Text('O Android manterá uma notificação visível com percentual da bateria na barra de status, corrente, temperatura e previsão de autonomia, mesmo ao remover a tarefa dos recentes. O sistema poderá recriar o serviço após uma interrupção involuntária. Você pode parar pela notificação ou aqui. As leituras serão guardadas no histórico privado e limitado do aparelho. Nenhum dado será compartilhado com outro aparelho.'),
          actions: [TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancelar')), FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Ativar'))],
        ));
        if (!mounted || accepted != true) return;
        final allowed = await _channel.invokeMethod<bool>('requestNotificationPermission');
        if (!mounted) return;
        if (allowed != true) throw StateError('Permita as notificações para iniciar.');
      }
      final ok = await _channel.invokeMethod<bool>(starting ? 'myPhoneWatchStart' : 'myPhoneWatchStop');
      if (!mounted) return;
      if (ok != true) throw StateError('Não foi possível alterar o monitoramento.');
      // startForegroundService only accepts the request; wait for actual service status.
      for (var i = 0; i < 8; i++) {
        final active = await _channel.invokeMethod<bool>('myPhoneWatchStatus');
        if (!mounted) return;
        if (active == starting) {
          setState(() { _active = active; _requested = starting; });
          return;
        }
        await Future<void>.delayed(const Duration(milliseconds: 250));
      }
      if (mounted) setState(() => _error = 'O Android não confirmou a mudança. Confira as notificações.');
    } catch (_) {
      if (mounted) setState(() => _error = 'Não foi possível alterar o monitoramento. Confira a permissão de notificações.');
    } finally {
      if (mounted) {
        setState(() => _busy = false);
        unawaited(_refresh());
      }
    }
  }

  @override
  void dispose() {
    _timer?.cancel();
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => EnergyPanel(child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
    Row(children: [Icon(Icons.monitor_heart_outlined, color: _active == true || _testActive ? energyAccent : Theme.of(context).colorScheme.onSurfaceVariant, size: 25), const SizedBox(width: 10), Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
      const Text('Monitoramento', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
      Text(_active == null ? 'Consultando serviço…' : _testActive ? 'Laboratório em execução' : _active! ? 'Serviço ativo' : _requested ? 'Serviço interrompido' : 'Desativado', style: Theme.of(context).textTheme.bodySmall),
    ])), Container(padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5), decoration: BoxDecoration(borderRadius: BorderRadius.circular(30), color: (_active == true || _testActive ? energyAccent : _requested ? const Color(0xffbf5c2a) : Theme.of(context).colorScheme.onSurfaceVariant).withValues(alpha: .12)), child: Text(_testActive || _active == true ? 'Ativo' : _active == null ? '—' : 'Inativo', style: TextStyle(fontSize: 12, fontWeight: FontWeight.w600, color: _active == true || _testActive ? energyAccent : _requested ? const Color(0xffa64c20) : Theme.of(context).colorScheme.onSurfaceVariant)))]),
    if (!_testActive && _active != null) ...[const Divider(height: 22), TextButton(onPressed: _busy ? null : () => unawaited(_toggle(_active != true)), child: Text(_active == true ? 'Parar monitoramento' : _requested ? 'Retomar monitoramento' : 'Ativar monitoramento'))],
    if (!_notifications && _active != null) const Text('Notificações bloqueadas.', style: TextStyle(fontSize: 12)),
    if (_restricted) const Text('Execução em segundo plano restrita pelo Android.', style: TextStyle(fontSize: 12)),
    if (_busy) const LinearProgressIndicator(),
    if (_error != null) Text(_error!, style: TextStyle(color: Theme.of(context).colorScheme.error)),
  ]));
}
