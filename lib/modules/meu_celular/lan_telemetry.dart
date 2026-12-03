import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'dart:math';

import 'package:flutter/services.dart';

import 'battery_snapshot.dart';

String _secret(int size) {
  final random = Random.secure();
  return base64UrlEncode(List<int>.generate(size, (_) => random.nextInt(256)))
      .replaceAll('=', '');
}

bool isPrivateIpv4(String value) {
  final address = InternetAddress.tryParse(value);
  if (address == null || address.type != InternetAddressType.IPv4) return false;
  final b = address.rawAddress;
  return b[0] == 10 || (b[0] == 172 && b[1] >= 16 && b[1] <= 31) ||
      (b[0] == 192 && b[1] == 168);
}

class TelemetryPair {
  const TelemetryPair(this.host, this.port, this.key);
  final String host;
  final int port;
  final String key;

  String encode() => Uri(scheme: 'uaisentinela', host: 'battery', queryParameters: {
    'v': '1', 'host': host, 'port': '$port', 'key': key,
  }).toString();

  static TelemetryPair decode(String raw) {
    final uri = Uri.tryParse(raw.trim());
    if (raw.length > 512 || uri == null || uri.scheme != 'uaisentinela' ||
        uri.host != 'battery' || uri.userInfo.isNotEmpty || uri.path.isNotEmpty ||
        uri.hasFragment || uri.queryParameters['v'] != '1') {
      throw const FormatException('Código de bateria inválido.');
    }
    final host = uri.queryParameters['host'] ?? '';
    final port = int.tryParse(uri.queryParameters['port'] ?? '');
    final key = uri.queryParameters['key'] ?? '';
    if (!isPrivateIpv4(host) || port == null || port < 1024 || port > 65535 ||
        !RegExp(r'^[A-Za-z0-9_-]{43}$').hasMatch(key) ||
        base64Url.decode(base64Url.normalize(key)).length != 32) {
      throw const FormatException('Endereço ou chave inválida.');
    }
    return TelemetryPair(host, port, key);
  }
}

class LanTelemetry {
  static const _channel = MethodChannel('uaisentinela/native');
  static const _timeout = Duration(seconds: 5);
  static const _path = '/battery/v1';
  static const _maxPacket = 6000;
  HttpServer? _server;
  bool _serving = false;
  int _generation = 0;
  final Set<String> _recent = {};
  bool get sharing => _server != null;

  static Future<List<String>> addresses() async {
    final interfaces = await NetworkInterface.list(type: InternetAddressType.IPv4);
    return interfaces.expand((i) => i.addresses).map((a) => a.address)
        .where(isPrivateIpv4).toSet().toList()..sort();
  }

  static Future<String> _crypt(String operation, String key, String value, String direction) async {
    final result = await _channel.invokeMethod<String>('myPhoneTelemetryCrypto', {
      'operation': operation, 'key': key, 'value': value, 'direction': direction,
    }).timeout(_timeout);
    if (result == null) throw const FormatException('Criptografia indisponível.');
    return result;
  }

  static Future<String> _read(Stream<List<int>> stream) async {
    final bytes = <int>[];
    await for (final chunk in stream.timeout(_timeout)) {
      if (bytes.length + chunk.length > _maxPacket) throw const FormatException('Pacote grande demais.');
      bytes.addAll(chunk);
    }
    return ascii.decode(bytes);
  }

  Future<TelemetryPair> start(String host) async {
    final closing = stop();
    final generation = _generation;
    await closing;
    if (!isPrivateIpv4(host) || !(await addresses()).contains(host)) {
      throw const FormatException('Escolha um endereço de rede privada deste aparelho.');
    }
    final key = _secret(32);
    final server = await HttpServer.bind(InternetAddress(host), 0, shared: false);
    if (generation != _generation) {
      await server.close(force: true);
      throw StateError('Compartilhamento cancelado.');
    }
    _server = server;
    server.idleTimeout = _timeout;
    server.listen((request) => unawaited(_handle(request, key, generation).catchError((Object _) {})));
    return TelemetryPair(host, server.port, key);
  }

  Future<void> stop() async {
    _generation++;
    final server = _server;
    _server = null;
    _recent.clear();
    _serving = false;
    await server?.close(force: true);
  }

  Future<void> _handle(HttpRequest request, String key, int generation) async {
    final response = request.response;
    if (_serving || generation != _generation || request.method != 'POST' ||
        request.uri.path != _path || request.contentLength < 1 ||
        request.contentLength > _maxPacket ||
        !isPrivateIpv4(request.connectionInfo?.remoteAddress.address ?? '')) {
      response.statusCode = HttpStatus.forbidden;
      await response.close();
      return;
    }
    _serving = true;
    try {
      final packet = await _read(request).timeout(_timeout);
      final challenge = await _crypt('open', key, packet, 'request');
      if (!RegExp(r'^[A-Za-z0-9_-]{22}$').hasMatch(challenge) || _recent.contains(challenge) || generation != _generation) {
        throw const FormatException('Pedido inválido.');
      }
      _recent.add(challenge);
      if (_recent.length > 128) _recent.remove(_recent.first);
      final reading = await _channel.invokeMapMethod<String, Object?>('myPhoneBattery').timeout(_timeout);
      if (reading == null || generation != _generation) throw StateError('Leitura indisponível.');
      // Lista positiva: somente informações de energia, nenhum GPS/identificador pessoal.
      final sample = <String, Object?>{
        for (final k in ['levelPercent', 'currentMa', 'temperatureC', 'voltageMv', 'batteryNetPowerW', 'updatedMs', 'state', 'powerSource', 'currentSource'])
          k: reading[k],
      };
      final sealed = await _crypt('seal', key, jsonEncode({'challenge': challenge, 'sample': sample}), 'response');
      if (generation != _generation) throw StateError('Compartilhamento encerrado.');
      response.headers.contentType = ContentType.text;
      response.headers.set(HttpHeaders.cacheControlHeader, 'no-store');
      response.write(sealed);
    } catch (_) {
      response.statusCode = HttpStatus.forbidden;
    } finally {
      if (generation == _generation) _serving = false;
      try { await response.close(); } catch (_) { /* conexão encerrada */ }
    }
  }

  static Future<BatterySnapshot> read(TelemetryPair pair) async {
    final client = HttpClient()..connectionTimeout = _timeout;
    client.findProxy = (_) => 'DIRECT';
    try {
      final challenge = _secret(16);
      final sealed = await _crypt('seal', pair.key, challenge, 'request');
      final uri = Uri(scheme: 'http', host: pair.host, port: pair.port, path: _path);
      final request = await client.postUrl(uri).timeout(_timeout);
      request.followRedirects = false;
      request.contentLength = sealed.length;
      request.write(sealed);
      final response = await request.close().timeout(_timeout);
      if (response.statusCode != HttpStatus.ok) throw StateError('Compartilhamento não autorizado ou indisponível.');
      final packet = await _read(response).timeout(_timeout);
      final raw = jsonDecode(await _crypt('open', pair.key, packet, 'response'));
      if (raw is! Map || raw['challenge'] != challenge || raw['sample'] is! Map) {
        throw const FormatException('Resposta inválida.');
      }
      return BatterySnapshot.fromMap(Map<Object?, Object?>.from(raw['sample'] as Map));
    } finally {
      client.close(force: true);
    }
  }
}
