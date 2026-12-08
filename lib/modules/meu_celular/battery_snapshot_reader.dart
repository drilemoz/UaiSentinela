import 'package:flutter/services.dart';

import 'battery_snapshot.dart';

/// Single Dart adapter to the existing native battery reader. No polling or cache.
class BatterySnapshotReader {
  const BatterySnapshotReader();

  static const _channel = MethodChannel('uaisentinela/native');

  Future<BatterySnapshot?> read() async {
    final raw = await _channel.invokeMapMethod<Object?, Object?>('myPhoneBattery');
    return raw == null ? null : BatterySnapshot.fromMap(raw);
  }
}
