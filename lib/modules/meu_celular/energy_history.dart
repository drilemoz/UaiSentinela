import 'dart:convert';
import 'dart:io';

import 'package:path_provider/path_provider.dart';

/// Histórico privado, limitado, com fila de gravação e substituição atômica.
class EnergyHistory {
  EnergyHistory._(this._resolveFile);
  EnergyHistory.forFile(File file) : _resolveFile = (() async => file);
  static final instance = EnergyHistory._(_defaultFile);
  final Future<File> Function() _resolveFile;
  Future<void> _queue = Future<void>.value();

  static Future<File> _defaultFile() async {
    final directory = await getApplicationSupportDirectory();
    await directory.create(recursive: true);
    return File('${directory.path}/meu_celular_energy_v1.json');
  }

  Future<List<Map<String, Object?>>> load() async {
    await _queue;
    final file = await _resolveFile();
    if (!await file.exists()) return [];
    final data = jsonDecode(await file.readAsString());
    if (data is! List) throw const FormatException('Histórico inválido');
    return data.whereType<Map<String, dynamic>>().map((entry) {
      final result = Map<String, Object?>.from(entry);
      if (result['reason'] == 'Em andamento') result['reason'] = 'Interrompido (última leitura salva)';
      return result;
    }).take(80).toList();
  }

  Future<void> save(List<Map<String, Object?>> reports) {
    final encoded = jsonEncode(reports.take(80).toList());
    final operation = _queue.then((_) async {
      final file = await _resolveFile();
      final temporary = File('${file.path}.tmp');
      await temporary.writeAsString(encoded, flush: true);
      await temporary.rename(file.path);
    });
    // Uma falha não impede novas tentativas; o chamador recebe o erro original.
    _queue = operation.then<void>((_) {}, onError: (Object error, StackTrace stack) {});
    return operation;
  }
}
