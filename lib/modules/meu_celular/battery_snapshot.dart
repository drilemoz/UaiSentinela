/// Leitura local. Valores ausentes não são convertidos em zero.
class BatterySnapshot {
  BatterySnapshot.fromMap(Map<Object?, Object?> values)
      : _values = Map<Object?, Object?>.unmodifiable(values);

  final Map<Object?, Object?> _values;

  double? number(String key) {
    final value = _values[key];
    return value is num && value.isFinite ? value.toDouble() : null;
  }

  String? label(String key) {
    final value = _values[key];
    return value is String && value.isNotEmpty ? value : null;
  }

  int? get percent {
    final value = number('levelPercent');
    return value != null && value >= 0 && value <= 100 ? value.round() : null;
  }

  double? get currentMa => number('currentMa');
  double? get voltageV => number('voltageMv') == null
      ? null
      : number('voltageMv')! / 1000;
  double? get powerW => number('batteryNetPowerW');
  double? get temperatureC => number('temperatureC');
  DateTime? get sampledAt {
    final value = number('updatedMs');
    return value == null ? null : DateTime.fromMillisecondsSinceEpoch(value.toInt());
  }

  String get direction {
    final value = currentMa;
    if (value == null) return 'Corrente indisponível';
    if (value > 0) return 'Entrada líquida';
    if (value < 0) return 'Saída líquida';
    return 'Corrente zero informada';
  }

  String get currentSource => switch (label('currentSource')) {
        'NOW' => 'Instantânea (Android)',
        'AVERAGE' => 'Média do hardware',
        'COUNTER' => 'Estimativa pelo contador de carga',
        _ => 'Indisponível',
      };
}
