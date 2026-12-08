import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/modules/meu_celular/battery_snapshot_reader.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('uaisentinela/native');
  final messenger = TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;
  const reader = BatterySnapshotReader();

  tearDown(() => messenger.setMockMethodCallHandler(channel, null));

  test('shared reader returns native values without introducing a cache', () async {
    var count = 0;
    messenger.setMockMethodCallHandler(channel, (call) async {
      expect(call.method, 'myPhoneBattery');
      count++;
      return <String, Object?>{'levelPercent': 80 + count};
    });
    expect((await reader.read())?.percent, 81);
    expect((await reader.read())?.percent, 82);
    expect(count, 2);
  });

  test('missing reading remains null', () async {
    messenger.setMockMethodCallHandler(channel, (_) async => null);
    expect(await reader.read(), isNull);
  });

  test('native failure reaches the caller', () async {
    messenger.setMockMethodCallHandler(channel, (_) async {
      throw PlatformException(code: 'unavailable');
    });
    await expectLater(reader.read(), throwsA(isA<PlatformException>()));
  });
}
