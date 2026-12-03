import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

/// O isolamento abrange apenas servicos do Uai Sentinela; nao controla o Android.
class TransmitterExclusivePolicy {
  const TransmitterExclusivePolicy._();
  static const MethodChannel _channel = MethodChannel('uaisentinela/transmitter_exclusive');
  static bool _enabled = false;
  static bool get enabled => _enabled;

  /// Ativar ANTES de construir a interface e inicializar servicos opcionais.
  static Future<void> apply(bool enabled) async {
    _enabled = enabled;
    try {
      await _channel.invokeMethod<void>('setExclusive', <String, Object>{'enabled': enabled});
    } on MissingPluginException {
      // Testes Flutter e plataformas nao Android.
    } on PlatformException catch (error) {
      debugPrint('Uai Sentinela: isolamento nativo indisponivel: $error');
      rethrow;
    }
  }
}
