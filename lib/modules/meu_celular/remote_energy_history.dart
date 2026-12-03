import 'dart:convert';
import 'dart:io';
import 'package:path_provider/path_provider.dart';
import 'battery_snapshot.dart';

/// Opt-in receiver-side battery history, never stores credentials or location.
class RemoteEnergyHistory {
  RemoteEnergyHistory._();
  static final instance = RemoteEnergyHistory._();
  Future<void> _queue = Future<void>.value();
  static const capacity = 500;
  Future<File> _file() async {
    final directory = await getApplicationSupportDirectory();
    await directory.create(recursive: true);
    return File('${directory.path}/meu_celular_remote_energy.json');
  }
  Future<List<Map<String, dynamic>>> _read(File file) async {
    if (!await file.exists()) return [];
    final raw = jsonDecode(await file.readAsString());
    if (raw is! List) throw const FormatException('Histórico inválido');
    return raw.whereType<Map<String, dynamic>>().take(capacity).toList();
  }
  Future<List<Map<String, dynamic>>> load() async { await _queue; return _read(await _file()); }
  Future<void> _mutate(Future<void> Function(File) action) {
    final operation = _queue.then((_) async => action(await _file()));
    _queue = operation.then<void>((_) {}, onError: (Object _, StackTrace __) {});
    return operation;
  }
  Future<void> add(String alias, BatterySnapshot sample, DateTime received) => _mutate((file) async {
    final rows = await _read(file);
    final row = <String, dynamic>{'alias': alias, 'receivedAt': received.toIso8601String(),
      'updatedMs': sample.number('updatedMs'), 'levelPercent': sample.percent, 'currentMa': sample.currentMa,
      'temperatureC': sample.temperatureC, 'voltageMv': sample.number('voltageMv'),
      'batteryNetPowerW': sample.powerW, 'currentSource': sample.label('currentSource'), 'powerSource': sample.label('powerSource')};
    final temp = File('${file.path}.tmp');
    await temp.writeAsString(jsonEncode([row, ...rows].take(capacity).toList()), flush: true);
    await temp.rename(file.path);
  });
  Future<void> clear() => _mutate((file) async { if (await file.exists()) await file.delete(); });
}
