import 'dart:async';

import 'package:flutter/material.dart';

import '../../widgets/uaisentinela_ui.dart';
import 'package:flutter/services.dart';
import 'package:qr_flutter/qr_flutter.dart';
import 'package:geolocator/geolocator.dart';
import 'remote_position_map.dart';
import 'remote_energy_history.dart';
import 'remote_energy_history_screen.dart';
import 'energy_alert_settings.dart';

import '../../screens/phone_pairing_scanner_screen.dart';
import 'battery_snapshot.dart';
import 'battery_snapshot_reader.dart';
import 'energy_ui.dart';
import 'lan_telemetry.dart';

class RemoteBatteryScreen extends StatefulWidget {
  const RemoteBatteryScreen({super.key});

  @override
  State<RemoteBatteryScreen> createState() => _RemoteBatteryScreenState();
}

class _RemoteBatteryScreenState extends State<RemoteBatteryScreen> with WidgetsBindingObserver {
  static const _channel = MethodChannel('uaisentinela/native');
  Timer? _statusTimer;
  bool _statusReady = false;
  bool _resumed = true;
  bool _checking = false;
  final _code = TextEditingController();
  TelemetryPair? _host;
  TelemetryPair? _peer;
  BatterySnapshot? _sample;
  BatterySnapshot? _localSample;
  DateTime? _received;
  Timer? _timer;
  bool _starting = false;
  bool _reading = false;
  String? _error;
  int _epoch = 0;
  int _failures = 0;
  DateTime? _retryAt;
  DateTime? _lastSaved;
  bool _recordHistory = false;
  String _alias = 'Celular remoto';
  String? _historyError;
  EnergyAlertSettings _limits = const EnergyAlertSettings(15,45);
  bool _low = false, _hot = false;

  Future<void> _rename() async {
    final controller = TextEditingController(text: _alias);
    final name = await showDialog<String>(context: context, builder: (context) => AlertDialog(scrollable: true, title: const Text('Nome deste aparelho'),content: TextField(controller: controller,maxLength: 40,decoration: const InputDecoration(labelText: 'Apelido local')),actions: [TextButton(onPressed: () => Navigator.pop(context),child: const Text('Cancelar')),FilledButton(onPressed: () => Navigator.pop(context,controller.text.trim()),child: const Text('Salvar'))]));
    controller.dispose();
    if (mounted && _peer != null && name != null && name.isNotEmpty) setState(() => _alias = name);
  }
  Future<void> _saveSample(BatterySnapshot sample, DateTime received, int epoch) async {
    if (!_recordHistory || _lastSaved != null && received.difference(_lastSaved!) < const Duration(seconds: 30)) return;
    _lastSaved = received;
    try { await RemoteEnergyHistory.instance.add(_alias, sample, received); if (mounted && epoch == _epoch && _historyError != null) setState(() => _historyError = null); }
    catch (_) { if (mounted && epoch == _epoch) setState(() => _historyError = 'Não foi possível salvar a leitura remota.'); }
  }

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _resumeStatus();
  }

  void _resumeStatus() {
    _statusTimer?.cancel();
    unawaited(_refreshHost());
    _statusTimer = Timer.periodic(const Duration(seconds: 2), (_) => unawaited(_refreshHost()));
  }

  Future<TelemetryPair?> _nativePair() async {
    final raw = await _channel.invokeMapMethod<String, Object?>('myPhoneShareStatus');
    if (raw == null) return null;
    final pair = TelemetryPair(raw['host'] as String, raw['port'] as int, raw['key'] as String);
    return TelemetryPair.decode(pair.encode());
  }

  Future<void> _refreshHost() async {
    if (_starting || _checking || !_resumed) return;
    _checking = true;
    try {
      final host = await _nativePair();
      final local = await const BatterySnapshotReader().read();
      if (!mounted || _starting || !_resumed) return;
      if (host != null && _peer != null) _stop();
      setState(() { _host = host; _localSample = local; _statusReady = true; });
    } catch (_) {
      if (mounted && !_starting) setState(() { _host = null; _statusReady = false; });
    } finally { _checking = false; }
  }

  Future<void> _publishPosition() async {
    final host = _host;
    if (host == null || _starting) return;
    final accepted = await showDialog<bool>(context: context, builder: (context) => AlertDialog(
      scrollable: true,
      title: const Text('Enviar minha posição?'),
      content: const Text('A posição atual ficará disponível para quem possui o código da sessão por até cinco minutos. Não haverá coleta contínua nem envio pela internet. Você pode retirar a posição a qualquer momento.'),
      actions: [TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancelar')), FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Enviar posição'))],
    ));
    if (!mounted || accepted != true || _host?.key != host.key) return;
    setState(() => _starting = true);
    try {
      var permission = await Geolocator.checkPermission();
      if (permission == LocationPermission.denied) permission = await Geolocator.requestPermission();
      if (permission != LocationPermission.always && permission != LocationPermission.whileInUse) throw StateError('Permissão negada');
      if (!mounted || !_resumed) return;
      final position = await Geolocator.getCurrentPosition(locationSettings: const LocationSettings(accuracy: LocationAccuracy.high, timeLimit: Duration(seconds: 20)));
      if (!mounted || !_resumed || _host?.key != host.key) return;
      final ok = await _channel.invokeMethod<bool>('myPhoneSharePosition', {
        'key': host.key, 'latitude': position.latitude, 'longitude': position.longitude,
        'accuracyM': position.accuracy, 'updatedMs': position.timestamp.millisecondsSinceEpoch,
      });
      if (ok != true) throw StateError('Sessão encerrada');
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Posição enviada por até cinco minutos.')));
    } catch (_) {
      if (mounted) setState(() => _error = 'Não foi possível enviar a posição. Verifique GPS, permissão e sessão.');
    } finally { if (mounted) setState(() => _starting = false); }
  }

  Future<void> _clearPosition() async {
    final host = _host;
    if (host == null) return;
    try {
      if (await _channel.invokeMethod<bool>('myPhoneClearPosition', {'key': host.key}) != true) throw StateError('Sessão encerrada');
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Posição retirada da sessão.')));
    } catch (_) { if (mounted) setState(() => _error = 'Não foi possível confirmar a retirada. Encerre a sessão.'); }
  }

  Future<void> _stopHost() async {
    if (_starting) return;
    setState(() => _starting = true);
    try {
      await _channel.invokeMethod<bool>('myPhoneShareStop');
      for (var i = 0; i < 12; i++) {
        if (await _nativePair() == null) {
          if (mounted) setState(() { _host = null; _error = null; });
          return;
        }
        await Future<void>.delayed(const Duration(milliseconds: 250));
      }
      throw StateError('Parada não confirmada.');
    } catch (_) {
      if (mounted) setState(() => _error = 'Parada não confirmada. Use a ação Parar compartilhamento na notificação.');
    } finally {
      if (mounted) { setState(() => _starting = false); unawaited(_refreshHost()); }
    }
  }

  void _stop({bool rebuild = true}) {
    _epoch++;
    _timer?.cancel();
    void clear() {
      _peer = null;
      _sample = null;
      _received = null;
      _starting = false;
      _reading = false;
      _error = null;
      _failures = 0;
      _retryAt = null;
      _lastSaved = null;
      _recordHistory = false;
      _alias = 'Celular remoto';
      _historyError = null;
      _low = false; _hot = false;
      _code.clear();
    }
    if (mounted && rebuild) { setState(clear); } else { clear(); }
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    _resumed = state == AppLifecycleState.resumed;
    if (!_resumed) {
      _statusTimer?.cancel();
      _timer?.cancel();
      _epoch++;
      _reading = false;
      if (_peer != null && mounted) setState(() => _error = 'Consulta pausada. Aguarde uma nova leitura.');
    } else {
      _resumeStatus();
      if (_peer != null) {
        unawaited(_poll(manual: true));
        _timer = Timer.periodic(const Duration(seconds: 5), (_) => unawaited(_poll()));
      }
    }
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _statusTimer?.cancel();
    _stop(rebuild: false);
    _code.dispose();
    super.dispose();
  }

  Future<void> _share() async {
    if (!_statusReady || _host != null || _peer != null || _starting) return;
    setState(() { _starting = true; _error = null; });
    try {
      final addresses = await LanTelemetry.addresses();
      if (!mounted) return;
      if (addresses.isEmpty) throw StateError('Conecte-se a uma rede Wi-Fi privada ou hotspot.');
      final selected = await showDialog<String>(context: context, builder: (context) => SimpleDialog(
        title: const Text('Autorizar compartilhamento'),
        children: [
          const Padding(padding: EdgeInsets.all(16), child: Text('Compartilhar somente bateria com seu aparelho autorizado, por até 2 horas, mesmo com a tela apagada. Uma notificação permanente permite parar a sessão. Quem tiver o código privado poderá consultar os dados até o encerramento e, se optar, guardar leituras de bateria no próprio aparelho. Selecione o IP da rede privada.')),
          for (final address in addresses) SimpleDialogOption(onPressed: () => Navigator.pop(context, address), child: Text(address)),
          SimpleDialogOption(onPressed: () => Navigator.pop(context), child: const Text('Cancelar')),
        ],
      ));
      if (!mounted || selected == null) return;
      if (await _channel.invokeMethod<bool>('requestNotificationPermission') != true || !mounted) return;
      if (await _channel.invokeMethod<bool>('requestLocalNetworkPermission') != true || !mounted) return;
      if (!_resumed) throw StateError('Volte ao aplicativo para iniciar.');
      final ok = await _channel.invokeMethod<bool>('myPhoneShareStart', {'host': selected});
      if (ok != true) throw StateError('Serviço indisponível.');
      for (var i = 0; i < 20; i++) {
        final pair = await _nativePair();
        if (!mounted) return;
        if (pair != null) { setState(() => _host = pair); return; }
        await Future<void>.delayed(const Duration(milliseconds: 250));
      }
      await _channel.invokeMethod<bool>('myPhoneShareStop');
      throw StateError('Serviço não confirmado.');
    } catch (_) {
      if (mounted) setState(() => _error = 'Não foi possível compartilhar. Confira rede local e notificações.');
    } finally {
      if (mounted) { setState(() => _starting = false); unawaited(_refreshHost()); }
    }
  }

  Future<void> _connect(String raw) async {
    if (!_statusReady || _host != null || _starting) return;
    setState(() => _starting = true);
    try {
      final pair = TelemetryPair.decode(raw);
      if (await _channel.invokeMethod<bool>('requestLocalNetworkPermission') != true) throw StateError('Permissão de rede local negada');
      if (!mounted || !_resumed || _host != null) return;
      try { _limits = await EnergyAlertSettings.load(); } catch (_) {}
      if (!mounted || !_resumed) return;
      _stop();
      setState(() => _peer = pair);
      unawaited(_poll());
      _timer = Timer.periodic(const Duration(seconds: 5), (_) => unawaited(_poll()));
    } catch (_) {
      if (mounted) setState(() => _error = 'Código inválido ou rede local indisponível.');
    } finally { if (mounted && _starting) setState(() => _starting = false); }
  }

  Future<void> _scan() async {
    final raw = await Navigator.of(context).push<String>(MaterialPageRoute<String>(
      builder: (_) => const PhonePairingScannerScreen(battery: true),
    ));
    if (mounted && raw != null) await _connect(raw);
  }

  Future<void> _poll({bool manual = false}) async {
    final pair = _peer;
    if (pair == null || _reading || !mounted || !_resumed || ModalRoute.of(context)?.isCurrent != true) return;
    final retryAt = _retryAt;
    if (!manual && retryAt != null && DateTime.now().isBefore(retryAt)) return;
    final epoch = _epoch;
    _reading = true;
    try {
      final sample = await LanTelemetry.read(pair);
      if (!mounted || epoch != _epoch || !_resumed || ModalRoute.of(context)?.isCurrent != true) return;
      final received = DateTime.now();
      setState(() {
        _sample = sample; _received = received; _error = null; _failures = 0; _retryAt = null;
        final level = sample.percent; final temp = sample.temperatureC;
        if (level != null) {
          if (level <= _limits.low) {
            _low = true;
          } else if (level >= _limits.low + 5) {
            _low = false;
          }
        }
        if (temp != null) {
          if (temp >= _limits.hot) {
            _hot = true;
          } else if (temp <= _limits.hot - 3) {
            _hot = false;
          }
        }
      });
      unawaited(_saveSample(sample, received, epoch));
    } catch (_) {
      if (mounted && epoch == _epoch) {
        setState(() {
          _failures = (_failures + 1).clamp(1, 4).toInt();
          final seconds = 5 * (1 << (_failures - 1));
          _retryAt = DateTime.now().add(Duration(seconds: seconds));
          _error = 'Sem comunicação. Nova tentativa em até $seconds segundos, enquanto a tela estiver aberta.';
        });
      }
    } finally {
      if (epoch == _epoch) _reading = false;
    }
  }

  String _metric(double? value, String unit, {int digits = 1, bool signed = false}) {
    if (value == null) return '—';
    return '${signed && value > 0 ? '+' : ''}${value.toStringAsFixed(digits).replaceAll('.', ',')} $unit';
  }

  Future<void> _addDevice() async {
    final method = await showModalBottomSheet<String>(context: context, showDragHandle: true, builder: (context) => SafeArea(child: Column(mainAxisSize: MainAxisSize.min, children: [
      const ListTile(title: Text('Adicionar aparelho', style: TextStyle(fontWeight: FontWeight.w700))),
      ListTile(leading: const Icon(Icons.qr_code_scanner), title: const Text('Escanear QR Code'), onTap: () => Navigator.pop(context, 'qr')),
      ListTile(leading: const Icon(Icons.key), title: const Text('Inserir código privado'), onTap: () => Navigator.pop(context, 'code')),
    ])));
    if (!mounted) return;
    if (method == 'qr') {
      await _scan();
      return;
    }
    if (method == 'code') {
      if (!mounted) return;
      _code.clear();
      final raw = await showDialog<String>(context: context, builder: (context) => AlertDialog(scrollable: true, title: const Text('Código privado de bateria'), content: TextField(controller: _code, obscureText: true, autocorrect: false, enableSuggestions: false, decoration: const InputDecoration(labelText: 'Código privado')), actions: [
        TextButton(onPressed: () async {
          final data = await Clipboard.getData(Clipboard.kTextPlain);
          if (!mounted || !context.mounted) return;
          _code.text = data?.text ?? '';
        }, child: const Text('Colar código')),
        TextButton(onPressed: () => Navigator.pop(context), child: const Text('Cancelar')),
        FilledButton(onPressed: () => Navigator.pop(context, _code.text), child: const Text('Conectar')),
      ]));
      if (mounted && raw != null) await _connect(raw);
      if (mounted) _code.clear();
    }
  }

  @override
  Widget build(BuildContext context) {
    final host = _host;
    final peer = _peer;
    final sample = _sample;
    final received = _received;
    return EnergyTheme(child: Scaffold(
      appBar: UaiSentinelaModuleHeader(title: 'Dispositivos', backOnLeft: true, actions: [IconButton(tooltip: 'Histórico remoto', icon: const Icon(Icons.history), onPressed: () => Navigator.of(context).push<void>(MaterialPageRoute<void>(builder: (_) => const RemoteEnergyHistoryScreen())))]),
      body: SafeArea(child: ListView(padding: const EdgeInsets.all(16), children: [
        EnergyPanel(child: Row(children: [const Icon(Icons.wifi, color: energyAccent, size: 30), const SizedBox(width: 12), Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [const Text('Rede local', style: TextStyle(fontWeight: FontWeight.w700, fontSize: 16)), Text('Conexão privada entre aparelhos', style: Theme.of(context).textTheme.bodySmall)]))])),
        const SizedBox(height: 16),
        if (!_statusReady) const Text('Consultando serviço Android…'),
        if (_error != null) Text(_error!, style: TextStyle(color: Theme.of(context).colorScheme.error)),
        if (host != null) ...[
          const ListTile(leading: Icon(Icons.wifi_tethering), title: Text('Compartilhando bateria'), subtitle: Text('Sessão de até 2 horas. Pode apagar a tela. Encerrar revoga o código.')),
          Center(child: QrImageView(data: host.encode(), size: 224, backgroundColor: Colors.white)),
          const SizedBox(height: 8),
          Text('IP: ${host.host} · Porta: ${host.port}', textAlign: TextAlign.center),
          OutlinedButton.icon(onPressed: () async {
            await Clipboard.setData(ClipboardData(text: host.encode()));
            if (context.mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Código copiado. Compartilhe somente com seu aparelho autorizado.')));
          }, icon: const Icon(Icons.copy), label: const Text('Copiar código privado')),
          OutlinedButton.icon(onPressed: _starting ? null : () => unawaited(_publishPosition()), icon: const Icon(Icons.my_location), label: const Text('Enviar posição atual (5 min)')),
          TextButton(onPressed: _starting ? null : () => unawaited(_clearPosition()), child: const Text('Retirar posição')),
          FilledButton(onPressed: _starting || !_statusReady ? null : () => unawaited(_stopHost()), child: const Text('Encerrar compartilhamento')),
        ] else if (peer != null) ...[
          ListTile(leading: const Icon(Icons.smartphone), title: Text(_alias), subtitle: Text(peer.host), trailing: IconButton(tooltip: 'Alterar nome', icon: const Icon(Icons.edit_outlined), onPressed: () => unawaited(_rename()))),
          SwitchListTile(title: const Text('Salvar histórico de bateria'), subtitle: const Text('Somente nesta sessão, uma leitura a cada 30 segundos; sem localização.'), value: _recordHistory, onChanged: (value) => setState(() { _recordHistory = value; _lastSaved = null; })),
          if (_historyError != null) Text(_historyError!),
          if (_error == null && (_low || _hot)) Card(child: ListTile(leading: const Icon(Icons.warning_amber_rounded), title: Text([if (_low) 'Bateria baixa', if (_hot) 'Temperatura elevada'].join(' · ')), subtitle: const Text('Alerta da última leitura remota.'))),
          if (sample == null && _error == null) const LinearProgressIndicator(),
          if (sample != null) Card(child: Padding(padding: const EdgeInsets.all(16), child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
            Text(sample.percent == null ? '—' : '${sample.percent}%', style: Theme.of(context).textTheme.headlineLarge),
            if (_error != null) const Text('Últimos dados recebidos — não atuais.'),
            Text(sample.direction),
            Text('Corrente líquida: ${_metric(sample.currentMa, 'mA', digits: 0, signed: true)}'),
            Text('Temperatura: ${_metric(sample.temperatureC, '°C')}'),
            Text('Tensão: ${_metric(sample.voltageV, 'V', digits: 3)}'),
            Text('Potência líquida: ${_metric(sample.powerW, 'W', digits: 2, signed: true)}'),
            Text('Fonte: ${sample.label('powerSource') ?? '—'}'),
            if (received != null) Text('Recebido às ${TimeOfDay.fromDateTime(received).format(context)}'),
          ]))),
          if (sample?.position != null && _error == null && received != null && DateTime.now().difference(received) < const Duration(seconds: 15))
            OutlinedButton.icon(onPressed: () {
              final position = sample!.position!;
              Navigator.of(context).push<void>(MaterialPageRoute<void>(builder: (_) => RemotePositionMap(position: position)));
            }, icon: const Icon(Icons.map_outlined), label: const Text('Ver posição enviada no mapa offline')),
          OutlinedButton.icon(onPressed: () => unawaited(_poll(manual: true)), icon: const Icon(Icons.refresh), label: const Text('Atualizar leitura')),
          FilledButton(onPressed: _stop, child: const Text('Desconectar')),
        ] else ...[
          const Text('Meu aparelho', style: TextStyle(fontWeight: FontWeight.w700, fontSize: 16)), const SizedBox(height: 10),
          EnergyPanel(child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
            Row(children: [const Icon(Icons.smartphone, size: 30), const SizedBox(width: 10), Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Text(_localSample?.label('device') ?? 'Este aparelho', style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 17)), const Text('Compartilhamento desativado', style: TextStyle(fontSize: 12))])), Text(_localSample?.percent == null ? '—' : '${_localSample!.percent}%', style: const TextStyle(fontSize: 23, fontWeight: FontWeight.w700))]),
            const Divider(height: 28), FilledButton.icon(onPressed: _starting || !_statusReady ? null : () => unawaited(_share()), icon: const Icon(Icons.wifi_tethering), label: const Text('Compartilhar bateria')),
          ])),
          if (_starting) const LinearProgressIndicator(),
          const SizedBox(height: 18), const Text('Aparelhos conectados', style: TextStyle(fontWeight: FontWeight.w700, fontSize: 16)), const SizedBox(height: 10),
          EnergyPanel(padding: const EdgeInsets.symmetric(vertical: 24, horizontal: 16), child: Column(children: [Icon(Icons.smartphone, size: 38, color: Theme.of(context).colorScheme.onSurfaceVariant), const SizedBox(height: 12), const Text('Nenhum aparelho conectado', style: TextStyle(fontWeight: FontWeight.w700), textAlign: TextAlign.center), const SizedBox(height: 8), const Text('Adicione outro celular para acompanhar sua bateria remotamente.', textAlign: TextAlign.center)])),
          const SizedBox(height: 10), OutlinedButton.icon(onPressed: _starting || !_statusReady ? null : () => unawaited(_addDevice()), icon: const Icon(Icons.add), label: const Text('Adicionar aparelho')),
        ],
        const SizedBox(height: 16), const Row(mainAxisAlignment: MainAxisAlignment.center, children: [Icon(Icons.lock_outline, size: 15), SizedBox(width: 6), Flexible(child: Text('Sem acesso externo pela internet', style: TextStyle(fontSize: 12)))]),
      ])),
    ));
  }
}
