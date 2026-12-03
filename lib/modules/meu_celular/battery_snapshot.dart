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
    if (value == null || value < 0 || value > 8640000000000000 ||
        value != value.roundToDouble()) {
      return null;
    }
    return DateTime.fromMillisecondsSinceEpoch(value.toInt());
  }

  Map<Object?, Object?>? get position {
    final raw = _values['position'];
    if (raw is! Map) return null;
    final lat = raw['latitude']; final lon = raw['longitude'];
    final accuracy = raw['accuracyM']; final timestamp = raw['updatedMs'];
    if (lat is! num || lon is! num || accuracy is! num || timestamp is! num ||
        !lat.isFinite || !lon.isFinite || !accuracy.isFinite || !timestamp.isFinite ||
        lat.abs() > 90 || lon.abs() > 180 || accuracy < 0 || accuracy > 10000) {
      return null;
    }
    return Map<Object?, Object?>.unmodifiable(raw);
  }

  String get estimateLabel {
    final target = label('estimateTarget');
    final minutes = number('estimateMinutes');
    if (minutes == null || minutes < 0 || minutes > 10080 ||
        minutes != minutes.roundToDouble()) {
      return 'Previsão indisponível';
    }
    if (target == 'FULL' && minutes == 0) return 'Carga completa';
    if (target != 'CHARGE' && target != 'DISCHARGE') {
      return 'Previsão indisponível';
    }
    final total = minutes.toInt();
    final duration = total < 60 ? '$total min' : '${total ~/ 60}h ${total % 60}min';
    return 'Até ${target == 'CHARGE' ? '100%' : '0%'}: ~$duration';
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
