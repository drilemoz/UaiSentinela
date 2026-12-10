import 'dart:math' as math;

import 'battery_snapshot.dart';

/// Adaptação das regras BatteryLabMath/BatterySessionMath do Uai Remoto.
/// A corrente é líquida na bateria, inclusive durante alimentação externa.
class EnergyRun {
  EnergyRun(this.kind, this.targetMinutes, BatterySnapshot first, {this.maxGapMs = 10000})
      : startedAt = first.sampledAt!,
        initialPercent = first.percent,
        _first = first,
        _last = first {
    _observe(first);
  }

  final int maxGapMs;
  final String kind;
  final int targetMinutes;
  final DateTime startedAt;
  final int? initialPercent;
  final BatterySnapshot _first;
  BatterySnapshot _last;
  int samples = 0;
  int observedMs = 0;
  int validCurrentMs = 0;
  double _weightedMaMs = 0;
  double? minimumMa;
  double? maximumMa;
  double? maxTemperatureC;
  double _tempSum = 0;
  int _tempCount = 0;
  bool _sameMode = true;

  int get elapsedMs => math.max(0, (_last.number('elapsedMs') ?? 0).toInt() -
      (_first.number('elapsedMs') ?? 0).toInt());
  double? get meanMa => validCurrentMs == 0 ? null : _weightedMaMs / validCurrentMs;
  double? get meanTemperatureC => _tempCount == 0 ? null : _tempSum / _tempCount;
  bool get complete => targetMinutes > 0 && elapsedMs >= targetMinutes * 60000;
  int? get finalPercent => _last.percent;
  int? get deltaPercent => initialPercent == null || finalPercent == null
      ? null : finalPercent! - initialPercent!;

  static double? _current(BatterySnapshot sample) {
    final value = sample.currentMa;
    return value != null && value.abs() <= 30000 &&
        const {'NOW', 'AVERAGE', 'COUNTER'}.contains(sample.label('currentSource'))
        ? value : null;
  }

  void _observe(BatterySnapshot sample) {
    samples++;
    final current = _current(sample);
    if (current != null) {
      minimumMa = minimumMa == null ? current : math.min(minimumMa!, current);
      maximumMa = maximumMa == null ? current : math.max(maximumMa!, current);
    }
    final temp = sample.temperatureC;
    if (temp != null && temp >= -30 && temp <= 100) {
      _tempSum += temp;
      _tempCount++;
      maxTemperatureC = maxTemperatureC == null ? temp : math.max(maxTemperatureC!, temp);
    }
  }

  bool add(BatterySnapshot next) {
    final previousElapsed = _last.number('elapsedMs');
    final nextElapsed = next.number('elapsedMs');
    final nextWall = next.sampledAt;
    final previousWall = _last.sampledAt;
    if (previousElapsed == null || nextElapsed == null || nextWall == null || previousWall == null) return false;
    final dt = (nextElapsed - previousElapsed).toInt();
    if (dt <= 0) return false;
    final wall = nextWall.difference(previousWall).inMilliseconds;
    final consistent = (dt <= 10000 || (maxGapMs > 10000 && dt <= maxGapMs)) && wall > 0 && (wall - dt).abs() <= 5000;
    final sameMode = next.number('statusCode') == _last.number('statusCode') &&
        next.number('pluggedCode') == _last.number('pluggedCode');
    _sameMode = _sameMode && consistent && sameMode;
    if (consistent) {
      observedMs += dt;
      final a = _current(_last);
      final b = _current(next);
      if (a != null && b != null && sameMode) {
        validCurrentMs += dt;
        _weightedMaMs += (a + b) / 2 * dt;
      }
    }
    _last = next;
    _observe(next);
    return true;
  }

  /// Estimativa conservadora: >=10 min contínuos, >=2 p.p. e estado estável.
  int? get forecastMinutes {
    final delta = deltaPercent;
    final percent = finalPercent;
    if (!_sameMode || elapsedMs < 600000 || samples < 3 || delta == null || percent == null) return null;
    final status = _last.number('statusCode');
    final plugged = _last.number('pluggedCode');
    final charging = status == 2 && plugged != null && plugged > 0 && delta >= 2;
    final discharging = status == 3 && delta <= -2;
    if (!charging && !discharging) return null;
    final rate = delta.abs() * 3600000 / elapsedMs;
    if (rate < .25 || rate > 40) return null;
    final minutes = ((charging ? 100 - percent : percent) * 60 / rate).ceil();
    return minutes <= 10080 ? minutes : null;
  }

  Map<String, Object?> report(String reason) => {
    'kind': kind, 'targetMinutes': targetMinutes,
    'startedAt': startedAt.toIso8601String(), 'endedAt': _last.sampledAt?.toIso8601String(),
    'durationMs': elapsedMs, 'observedMs': observedMs, 'validCurrentMs': validCurrentMs,
    'samples': samples, 'initialPercent': initialPercent, 'finalPercent': finalPercent,
    'deltaPercent': deltaPercent, 'minimumMa': minimumMa, 'maximumMa': maximumMa,
    'meanMa': meanMa, 'meanTemperatureC': meanTemperatureC, 'maxTemperatureC': maxTemperatureC,
    'forecastMinutes': forecastMinutes, 'reason': reason,
  };
}
