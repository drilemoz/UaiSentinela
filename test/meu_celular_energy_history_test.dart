import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/modules/meu_celular/energy_history.dart';

void main() {
  test('ordered atomic writes, retained history and interrupted recovery', () async {
    final dir = await Directory.systemTemp.createTemp('energy-history-');
    try {
      final file = File('${dir.path}/history.json');
      final store = EnergyHistory.forFile(file);
      expect(await store.load(), isEmpty);
      final first = store.save([{'kind': 'Solar', 'reason': 'Em andamento'}]);
      final second = store.save([
        {'kind': 'Solar', 'reason': 'Em andamento'},
        ...List.generate(90, (index) => {'kind': 'Descarga', 'reason': 'Concluído', 'index': index}),
      ]);
      await Future.wait([first, second]);
      final restored = await EnergyHistory.forFile(file).load();
      expect(restored.length, 80);
      expect(restored.first['reason'], 'Interrompido (última leitura salva)');
      expect(restored[1]['kind'], 'Descarga');
      expect(await File('${file.path}.tmp').exists(), false);
    } finally {
      await dir.delete(recursive: true);
    }
  });
}
