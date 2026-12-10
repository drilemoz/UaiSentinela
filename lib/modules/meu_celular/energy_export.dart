import 'dart:convert';
import 'package:flutter/services.dart';

/// Deliberate export of energy data only. No keys or positions.
class EnergyExport {
  static const _channel = MethodChannel('uaisentinela/native');
  static const sampleFields = ['alias','receivedAt','updatedMs','elapsedMs','levelPercent','currentMa','currentSource','temperatureC','voltageMv','batteryNetPowerW','statusCode','pluggedCode','powerSource'];
  static const reportFields = ['kind','equipment','source','targetMinutes','startedAt','endedAt','durationMs','observedMs','validCurrentMs','samples','initialPercent','finalPercent','deltaPercent','minimumMa','maximumMa','meanMa','meanTemperatureC','maxTemperatureC','forecastMinutes','reason'];
  static String _csv(Object? value) {
    var text = value?.toString() ?? '';
    // Neutralize spreadsheet formulas in user-entered labels, not numbers.
    if (value is String && RegExp(r'^\s*[=+\-@]').hasMatch(text)) text = "'$text";
    return '"${text.replaceAll('"','""')}"';
  }
  static String encode(List<Map<String, dynamic>> rows, String format, {bool reports = false}) {
    final fields = reports ? reportFields : sampleFields;
    final filtered = rows.map((row) => {for (final field in fields) if (row.containsKey(field)) field: row[field]}).toList();
    if (format == 'json') return const JsonEncoder.withIndent('  ').convert(filtered);
    if (format != 'csv') throw ArgumentError('Formato inválido');
    return [fields.join(','), ...filtered.map((row) => fields.map((field) => _csv(row[field])).join(','))].join('\r\n');
  }
  static Future<void> share(List<Map<String, dynamic>> rows, String format, {bool reports = false}) async {
    final ok = await _channel.invokeMethod<bool>('myPhoneExportEnergy', {'format': format, 'text': encode(rows, format, reports: reports)});
    if (ok != true) throw StateError('Não foi possível compartilhar o arquivo');
  }
}
