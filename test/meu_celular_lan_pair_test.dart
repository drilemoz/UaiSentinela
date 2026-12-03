import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/modules/meu_celular/lan_telemetry.dart';

void main() {
  final key = List.filled(43, 'A').join();
  test('QR de bateria round-trip', () {
    final pair = TelemetryPair('192.168.43.1', 12345, key);
    final decoded = TelemetryPair.decode(pair.encode());
    expect(decoded.host, pair.host);
    expect(decoded.port, pair.port);
    expect(decoded.key, pair.key);
  });
  test('bloqueia IP público e loopback', () {
    for (final host in ['8.8.8.8', '127.0.0.1', 'example.com', '::1']) {
      expect(() => TelemetryPair.decode(TelemetryPair(host, 12345, key).encode()), throwsFormatException);
    }
  });
  test('bloqueia código de câmera, porta privilegiada e chave curta', () {
    expect(() => TelemetryPair.decode('uaisentinela://pair?v=1'), throwsFormatException);
    expect(() => TelemetryPair.decode(TelemetryPair('10.0.0.1', 80, key).encode()), throwsFormatException);
    expect(() => TelemetryPair.decode(const TelemetryPair('10.0.0.1', 12345, 'abc').encode()), throwsFormatException);
  });
}
