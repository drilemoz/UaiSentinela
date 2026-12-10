import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/modules/meu_celular/battery_snapshot.dart';
import 'package:uaisentinela/modules/meu_celular/energy_run.dart';

BatterySnapshot sample(int elapsed, double? current, {int percent = 50, int status = 2, int plugged = 2, String source = 'NOW', int? wall}) => BatterySnapshot.fromMap({
  'updatedMs': 1700000000000 + (wall ?? elapsed), 'elapsedMs': elapsed,
  'levelPercent': percent, 'statusCode': status, 'pluggedCode': plugged,
  'currentMa': current, 'currentSource': source, 'temperatureC': 39.0,
});

void main() {
  test('weighted signed current and extrema', () {
    final run = EnergyRun('Solar', 15, sample(0, -100));
    run.add(sample(3000, 100));
    run.add(sample(9000, 300));
    expect(run.meanMa, closeTo(133.333333, .001));
    expect(run.minimumMa, -100);
    expect(run.maximumMa, 300);
    expect(run.validCurrentMs, 9000);
    expect(run.meanTemperatureC, 39);
  });
  test('gaps, invalid sensors and duplicate readings do not count', () {
    final run = EnergyRun('Solar', 5, sample(0, 100));
    run.add(sample(3000, null));
    run.add(sample(30000, 100));
    expect(run.add(sample(30000, 200)), false);
    expect(run.validCurrentMs, 0);
    expect(run.observedMs, 3000);
    expect(run.meanMa, isNull);
    expect(run.forecastMinutes, isNull);
  });
  test('forecast needs 10 min, 2 percentage points and stable state', () {
    final run = EnergyRun('Solar', 10, sample(0, 200));
    for (var t = 3000; t <= 600000; t += 3000) {
      run.add(sample(t, 200, percent: t == 600000 ? 52 : 50));
    }
    expect(run.complete, true);
    expect(run.deltaPercent, 2);
    expect(run.forecastMinutes, 240);
    run.add(sample(603000, -100, status: 3, plugged: 0));
    expect(run.forecastMinutes, isNull);
  });
  test('Power Bank free duration only ends manually', () {
    final run = EnergyRun('Power Bank', 0, sample(0, 100));
    run.add(sample(3000, 100));
    expect(run.complete, false);
    expect(run.report('Finalizado manualmente')['kind'], 'Power Bank');
  });
  test('clock changes exclude interval', () {
    final run = EnergyRun('Livre', 5, sample(0, 10));
    run.add(sample(3000, 10, wall: 90000));
    expect(run.validCurrentMs, 0);
  });
}
