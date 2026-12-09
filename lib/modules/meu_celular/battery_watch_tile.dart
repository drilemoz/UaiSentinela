import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'energy_alert_settings.dart';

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
  Widget build(BuildContext context) => Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
    SwitchListTile(contentPadding: EdgeInsets.zero,
      secondary: const Icon(Icons.notifications_active_outlined),
      title: const Text('Monitoramento em segundo plano'),
      subtitle: Text(_active == null ? 'Consultando serviço Android…' : _testActive ? 'Laboratório em execução' : _active! ? 'Ativo · notificação permanente' : _requested ? 'Interrompido · retome manualmente se necessário' : 'Desativado · somente neste aparelho'),
      value: (_active ?? false) || _requested,
      onChanged: _busy || _active == null || _testActive ? null : (value) => unawaited(_toggle(value))),
    if (_requested && _active == false && !_testActive)
      TextButton.icon(onPressed: _busy ? null : () => unawaited(_toggle(true)), icon: const Icon(Icons.play_arrow), label: const Text('Retomar monitoramento')),
    if (!_notifications && _active != null) const Text('Notificações bloqueadas. Confira as permissões e o canal Monitor de bateria local.'),
    if (_restricted) const Text('O Android restringe a execução em segundo plano. Confira as configurações de bateria do aplicativo.'),
    const Text('Alertas configuráveis de bateria, temperatura e fonte desconectada. Registra histórico local. Para testes com a tela apagada, use o laboratório em segundo plano. O compartilhamento remoto é controlado em Outros aparelhos.'),
    TextButton.icon(onPressed: () => EnergyAlertSettings.edit(context), icon: const Icon(Icons.settings_outlined), label: const Text('Limites dos alertas')),
    if (_busy) const LinearProgressIndicator(),
    if (_error != null) Text(_error!, style: TextStyle(color: Theme.of(context).colorScheme.error)),
  ]);
}
