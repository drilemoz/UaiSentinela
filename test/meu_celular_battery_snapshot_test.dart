import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/modules/meu_celular/battery_snapshot.dart';

void main() {
  test('preserva corrente e potência negativas mesmo com carregador', () {
    final sample = BatterySnapshot.fromMap(<Object?, Object?>{
      'levelPercent': 55, 'currentMa': -210, 'batteryNetPowerW': -0.84,
      'voltageMv': 4000, 'state': 'Carregando', 'currentSource': 'NOW',
    });
    expect(sample.percent, 55);
    expect(sample.currentMa, -210);
    expect(sample.powerW, -0.84);
    expect(sample.voltageV, 4);
    expect(sample.direction, 'Saída líquida');
  });
  test('não inventa medições ausentes ou inválidas', () {
    final sample = BatterySnapshot.fromMap(<Object?, Object?>{
      'levelPercent': 120, 'currentMa': double.nan,
    });
    expect(sample.percent, isNull);
    expect(sample.currentMa, isNull);
    expect(sample.voltageV, isNull);
    expect(sample.direction, 'Corrente indisponível');
  });
  test('zero não significa sensor ausente', () {
    final sample = BatterySnapshot.fromMap(<Object?, Object?>{'currentMa': 0});
    expect(sample.currentMa, 0);
    expect(sample.direction, 'Corrente zero informada');
  });
  test('formata previsões de carga e descarga sem inventar valores', () {
    BatterySnapshot sample(String target, Object? minutes) =>
        BatterySnapshot.fromMap(<Object?, Object?>{
          'estimateTarget': target, 'estimateMinutes': minutes,
        });
    expect(sample('CHARGE', 156).estimateLabel, 'Até 100%: ~2h 36min');
    expect(sample('DISCHARGE', 228).estimateLabel, 'Até 0%: ~3h 48min');
    expect(sample('FULL', 0).estimateLabel, 'Carga completa');
    expect(sample('DISCHARGE', null).estimateLabel, 'Previsão indisponível');
    expect(sample('DISCHARGE', -1).estimateLabel, 'Previsão indisponível');
    expect(sample('UNKNOWN', 30).estimateLabel, 'Previsão indisponível');
  });
  test('rejeita horários de leitura inválidos sem lançar exceção', () {
    for (final value in <Object?>[null, -1, 1.5, double.nan, 1e20]) {
      final sample = BatterySnapshot.fromMap({'updatedMs': value});
      expect(sample.sampledAt, isNull);
    }
    final valid = BatterySnapshot.fromMap({'updatedMs': 1700000000000});
    expect(valid.sampledAt?.millisecondsSinceEpoch, 1700000000000);
  });
}
