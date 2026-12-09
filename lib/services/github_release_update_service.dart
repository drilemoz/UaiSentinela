import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'dart:math' as math;

import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import '../core/app_metadata.dart';

/// Fonte fixa do aplicativo: não aceita URL de APK arbitrária, token ou segredo.
class UaiSentinelaGitHubRelease {
  const UaiSentinelaGitHubRelease({
    required this.version,
    required this.build,
    required this.tag,
    required this.assetName,
    required this.downloadUrl,
    required this.releaseUrl,
    required this.size,
    required this.notes,
    required this.sha256Digest,
  });

  final String version;
  final int build;
  final String tag;
  final String assetName;
  final Uri? downloadUrl;
  final Uri releaseUrl;
  final int size;
  final String notes;
  final String? sha256Digest;

  String get notesDisplay => notes
      .replaceAllMapped(RegExp(r'\[([^\]\n]+)\]\((https?://[^)\n]+)\)'), (match) => '${match[1]} — ${match[2]}')
      .replaceAll(RegExp(r'^#{1,6}\s+', multiLine: true), '')
      .replaceAll(RegExp(r'^\s*[-*] ', multiLine: true), '• ')
      .replaceAll('**', '');

  /// Remove links automáticos de comparação do resumo visual, sem modificar
  /// as notas originais nem a URL da release oficial.
  String get notesForReading => notesDisplay.split('\n')
      .where((line) => !RegExp(r'^\s*(?:[•*-]\s*)?(?:Full Changelog|Changelog completo)\s*:', caseSensitive: false).hasMatch(line))
      .join('\n').trim();

  String get notesSummary {
    final lines = notesForReading.split('\n').map((line) => line.trim())
        .where((line) => line.isNotEmpty && !line.startsWith('---'))
        .take(2);
    final excerpt = lines.join(' ').replaceAll(RegExp(r'https?://\S+'), '[link]').trim();
    if (excerpt.isEmpty) return notes.trim().isEmpty ? 'Sem descrição publicada.' : 'Consultar alterações no GitHub.';
    return excerpt.length > 180 ? '${excerpt.substring(0, 180)}…' : excerpt;
  }

  String get architecture {
    for (final abi in UaiSentinelaGitHubReleasePolicy.supportedReleaseAbis) {
      if (assetName.endsWith('-$abi.apk')) return abi;
    }
    return 'universal';
  }

  String get architectureLabel => switch (architecture) {
    'arm64-v8a' => 'ARM64 (64 bits)',
    'armeabi-v7a' => 'ARM (32 bits)',
    'x86_64' => 'x86_64 (64 bits)',
    _ => 'universal',
  };

  /// A versão pode existir mesmo quando o arquivo para atualização interna
  /// está ausente, excede o limite permitido ou não possui digest confiável.
  bool get hasDownloadableApk =>
      downloadUrl != null && size > 0 && sha256Digest != null;
}

class UaiSentinelaGitHubReleasePolicy {
  const UaiSentinelaGitHubReleasePolicy._();

  static const repository = 'drilemoz/UaiSentinela';
  static const supportedReleaseAbis = ['arm64-v8a', 'armeabi-v7a', 'x86_64'];
  static const maxApkBytes = 600 * 1024 * 1024;
  static const maxResponseBytes = 4 * 1024 * 1024;
  static final _tag = RegExp(r'^v?(\d+)\.(\d+)\.(\d+)\+(\d+)$');
  static final _digest = RegExp(r'^sha256:([a-fA-F0-9]{64})$');

  /// Ignora rascunhos, ativos sem upload finalizado, ABIs incompatíveis e
  /// versões antigas. Não confia em URLs retornadas por terceiros.
  static List<UaiSentinelaGitHubRelease> history(String body, {List<String> supportedAbis = const []}) {
    final entries = jsonDecode(body);
    if (entries is! List) throw const FormatException('Resposta inválida do GitHub');
    final byBuild = <int, UaiSentinelaGitHubRelease>{};
    for (final entry in entries.take(40)) {
      final release = newest(jsonEncode([entry]), installedVersion: '0.0.0', installedBuild: 0, supportedAbis: supportedAbis);
      if (release != null) byBuild.putIfAbsent(release.build, () => release);
    }
    return byBuild.values.toList()..sort((a, b) => b.build.compareTo(a.build));
  }

  static UaiSentinelaGitHubRelease? newest(
    String body, {
    String installedVersion = AppMetadata.version,
    int installedBuild = AppMetadata.build,
    List<String> supportedAbis = const [],
  }) {
    final installed = installedVersion.split('.').map(int.tryParse).toList();
    if (installed.length != 3 || installed.any((value) => value == null)) {
      return null;
    }
    final decoded = jsonDecode(body);
    if (decoded is! List) throw const FormatException('Resposta inválida do GitHub');
    final preferredAbis = <String>{
      ...supportedAbis.where(supportedReleaseAbis.contains),
      'universal',
    };
    UaiSentinelaGitHubRelease? chosen;
    for (final entry in decoded.take(40)) {
      if (entry is! Map || entry['draft'] == true || entry['prerelease'] == true) continue;
      final tag = entry['tag_name'];
      if (tag is! String) continue;
      final match = _tag.firstMatch(tag);
      if (match == null) continue;
      final parts = <int>[];
      for (var i = 1; i <= 4; i++) {
        final value = int.tryParse(match.group(i)!);
        if (value == null) break;
        parts.add(value);
      }
      if (parts.length != 4) continue;
      final version = '${parts[0]}.${parts[1]}.${parts[2]}';
      final build = parts[3];
      final tuple = parts.take(3).toList();
      var newerVersion = false;
      for (var i = 0; i < 3; i++) {
        if (tuple[i] != installed[i]) {
          newerVersion = tuple[i] > installed[i]!;
          break;
        }
        if (i == 2) newerVersion = build > installedBuild;
      }
      if (!newerVersion || build <= installedBuild) continue;
      // A descoberta da versão é independente da elegibilidade do APK.
      // Caso o GitHub publique uma Release com arquivo grande/ausente,
      // mostrar a nova versão, nunca afirmar que o app está atualizado.
      var assetName = 'UaiSentinela-v$version+$build-universal.apk';
      final releaseUrl = Uri.parse(
        'https://github.com/$repository/releases/tag/$tag',
      );
      Uri? downloadUrl;
      var size = 0;
      String? digest;
      final assets = entry['assets'];
      if (assets is List) {
        // Prioridade informada pelo Android; universal somente como reserva.
        // Um ativo sem digest não impede a escolha de outro verificável.
        for (final abi in preferredAbis) {
          final name = 'UaiSentinela-v$version+$build-$abi.apk';
          final expectedUrl = Uri.parse(
            'https://github.com/$repository/releases/download/$tag/$name',
          );
          for (final asset in assets) {
            if (asset is! Map || asset['name'] != name) continue;
            if (asset['state'] != 'uploaded') continue;
            final rawUrl = asset['browser_download_url'];
            final sourceUrl = rawUrl is String ? Uri.tryParse(rawUrl) : null;
            if (sourceUrl == null ||
                sourceUrl.scheme != 'https' ||
                sourceUrl.host != 'github.com' ||
                sourceUrl.userInfo.isNotEmpty ||
                sourceUrl.hasPort ||
                sourceUrl.hasQuery ||
                sourceUrl.hasFragment ||
                !listEquals(sourceUrl.pathSegments, expectedUrl.pathSegments)) {
              continue;
            }
            final assetSize = asset['size'];
            if (assetSize is! int || assetSize <= 0 || assetSize > maxApkBytes) {
              continue;
            }
            final rawDigest = asset['digest'];
            final candidateDigest = rawDigest is String
                ? _digest.firstMatch(rawDigest)?.group(1)?.toLowerCase()
                : null;
            if (downloadUrl == null || candidateDigest != null) {
              assetName = name;
              downloadUrl = sourceUrl;
              size = assetSize;
              digest = candidateDigest;
            }
            if (digest != null) break;
          }
          if (digest != null) break;
        }
      }
      final notes = entry['body'] is String
          ? (entry['body'] as String).substring(
              0, math.min(16000, (entry['body'] as String).length))
          : '';
      final release = UaiSentinelaGitHubRelease(
        version: version,
        build: build,
        tag: tag,
        assetName: assetName,
        downloadUrl: downloadUrl,
        releaseUrl: releaseUrl,
        size: size,
        notes: notes,
        sha256Digest: digest,
      );
      if (chosen == null || release.build > chosen.build) chosen = release;
    }
    return chosen;
  }
}

enum UaiSentinelaUpdateStatus { idle, checking, upToDate, available, error }

class UaiSentinelaGitHubUpdateService extends ChangeNotifier {
  UaiSentinelaGitHubUpdateService._();
  static final instance = UaiSentinelaGitHubUpdateService._();
  static const _native = MethodChannel('uaisentinela/updates');

  UaiSentinelaUpdateStatus status = UaiSentinelaUpdateStatus.idle;
  UaiSentinelaGitHubRelease? latest;
  String? message;
  bool downloading = false;
  bool readyToInstall = false;
  int downloadedBytes = 0;
  int totalBytes = 0;
  double speedBytesPerSecond = 0;
  String? downloadError;

  DateTime? _lastAutomaticCheck;
  bool get changingDownload => _changingDownload;
  bool wifiOnly = true;
  bool autoDownload = false;
  bool preferencesLoaded = false;
  List<UaiSentinelaGitHubRelease> history = const [];
  DateTime? checkedAt;
  String? historyError;

  Future<void> loadPreferences() async {
    try {
      final data = await _native.invokeMapMethod<String, dynamic>('autoPreferences');
      if (data != null) {
        autoDownload = data['enabled'] == true;
        wifiOnly = data['wifiOnly'] != false;
        preferencesLoaded = true;
      }
    } on PlatformException catch (error) {
      downloadError = error.message;
    } on MissingPluginException {
      preferencesLoaded = false;
    }
    notifyListeners();
  }

  Future<void> setAutomatic(bool enabled, {bool? wifi}) async {
    if (_changingDownload || !preferencesLoaded) return;
    _changingDownload = true;
    notifyListeners();
    try {
      final data = await _native.invokeMapMethod<String, dynamic>('setAutoPreferences', {'enabled': enabled, 'wifiOnly': wifi ?? wifiOnly});
      if (data == null) throw const FormatException('Preferências indisponíveis');
      autoDownload = data['enabled'] == true;
      wifiOnly = data['wifiOnly'] != false;
      downloadError = null;
    } catch (error) {
      downloadError = error is PlatformException ? error.message : 'Não foi possível salvar preferências.';
    } finally {
      _changingDownload = false;
      notifyListeners();
    }
  }

  Future<void> loadHistory() async {
    try {
      final body = await _native.invokeMethod<String>('releaseBody', {'force': false});
      if (body == null) throw const FormatException('Resposta vazia do GitHub');
      history = UaiSentinelaGitHubReleasePolicy.history(body, supportedAbis: await _readSupportedAbis());
      historyError = null;
      checkedAt = DateTime.now();
    } catch (error) {
      historyError = _errorMessage(error);
    }
    notifyListeners();
  }
  String downloadState = 'none';
  String? downloadMessage;
  Future<void>? _refreshFuture;
  bool _changingDownload = false;
  DateTime? _progressAt;
  int _progressBytes = 0;
  String? _dismissedVersion;
  String? _announcedReadyTag;

  static const _checkFrequency = Duration(minutes: 1);

  Future<UaiSentinelaGitHubRelease?> checkOnForeground() async {
    await refreshDownload();
    if (readyToInstall && latest != null && _announcedReadyTag != latest!.tag) {
      _announcedReadyTag = latest!.tag;
      return latest;
    }
    if (downloading || readyToInstall || status == UaiSentinelaUpdateStatus.checking) {
      return null;
    }
    final now = DateTime.now();
    if (_lastAutomaticCheck != null &&
        now.difference(_lastAutomaticCheck!) < _checkFrequency) {
      return null;
    }
    _lastAutomaticCheck = now;
    await check(force: false);
    final release = latest;
    if (status == UaiSentinelaUpdateStatus.available &&
        release != null && _dismissedVersion != release.tag) {
      return release;
    }
    return null;
  }

  void dismiss(UaiSentinelaGitHubRelease release) {
    _dismissedVersion = release.tag;
  }

  Future<void> check({bool force = true}) async {
    if (status == UaiSentinelaUpdateStatus.checking || _changingDownload) return;
    await refreshDownload();
    if (status == UaiSentinelaUpdateStatus.checking || downloading || readyToInstall || _changingDownload) return;
    status = UaiSentinelaUpdateStatus.checking;
    message = null;
    notifyListeners();
    try {
      final body = await _native.invokeMethod<String>('releaseBody', {'force': force});
      if (body == null) throw const FormatException('Resposta vazia do GitHub');
      final abis = await _readSupportedAbis();
      final release = UaiSentinelaGitHubReleasePolicy.newest(
        body,
        supportedAbis: abis,
      );
      history = UaiSentinelaGitHubReleasePolicy.history(body, supportedAbis: abis);
      historyError = null;
      checkedAt = DateTime.now();
      latest = release;
      downloadState = 'none';
      downloadMessage = null;
      downloadError = null;
      readyToInstall = false;
      status = release == null ? UaiSentinelaUpdateStatus.upToDate : UaiSentinelaUpdateStatus.available;
    } catch (error) {
      status = UaiSentinelaUpdateStatus.error;
      message = _errorMessage(error);
      historyError = message;
    } finally {
      notifyListeners();
    }
  }

  static Future<List<String>> _readSupportedAbis() async {
    try {
      return await _native.invokeListMethod<String>('supportedAbis') ?? const [];
    } on PlatformException {
      return const [];
    } on MissingPluginException {
      return const [];
    }
  }

  static String _errorMessage(Object error) {
    if (error is SocketException) return 'Sem internet ou DNS indisponível. Tente novamente com conexão.';
    if (error is TimeoutException) return 'O GitHub demorou para responder. Tente novamente.';
    if (error is HandshakeException) return 'Falha de certificado/SSL ao acessar o GitHub.';
    if (error is HttpException) return error.message;
    if (error is PlatformException && error.message != null) return error.message!;
    return 'Não foi possível consultar as atualizações. Verifique sua conexão.';
  }

  void setWifiOnly(bool value) {
    if (downloading || _changingDownload || readyToInstall) return;
    unawaited(setAutomatic(autoDownload, wifi: value));
  }

  void _applyDownload(Map<String, dynamic> data) {
    final state = data['state'] as String? ?? 'none';
    downloadState = state;
    downloadMessage = data['message'] as String?;
    downloading = const ['queued', 'running', 'paused'].contains(state);
    readyToInstall = state == 'ready';
    if (state == 'none') {
      downloadedBytes = 0;
      totalBytes = 0;
      speedBytesPerSecond = 0;
      _progressAt = null;
      _announcedReadyTag = null;
      return;
    }
    final tag = data['tag'] as String;
    latest = UaiSentinelaGitHubRelease(
      version: data['version'] as String,
      build: data['build'] as int,
      tag: tag,
      assetName: data['name'] as String,
      downloadUrl: Uri.parse(data['url'] as String),
      releaseUrl: Uri.parse('https://github.com/${UaiSentinelaGitHubReleasePolicy.repository}/releases/tag/$tag'),
      size: data['size'] as int,
      notes: data['notes'] as String? ?? '',
      sha256Digest: data['sha256'] as String,
    );
    status = UaiSentinelaUpdateStatus.available;
    totalBytes = data['size'] as int;
    final bytes = data['bytes'] as int? ?? 0;
    final now = DateTime.now();
    final elapsed = _progressAt == null ? 0 : now.difference(_progressAt!).inMilliseconds;
    speedBytesPerSecond = state == 'running' && elapsed > 0 && bytes >= _progressBytes
        ? (bytes - _progressBytes) * 1000 / elapsed : 0;
    _progressAt = now;
    _progressBytes = bytes;
    downloadedBytes = bytes;
    downloadError = state == 'failed' ? downloadMessage : null;
  }

  /// Reconnects to the system job even after Flutter/process recreation.
  Future<void> refreshDownload() {
    if (_changingDownload || status == UaiSentinelaUpdateStatus.checking) return Future<void>.value();
    return _refreshFuture ??= _readDownloadStatus();
  }

  Future<void> _readDownloadStatus() async {
    try {
      final data = await _native.invokeMapMethod<String, dynamic>('downloadStatus');
      if (data != null && !_changingDownload) _applyDownload(data);
    } on PlatformException catch (error) {
      downloadError = error.message ?? 'Não foi possível consultar o download.';
    } on MissingPluginException {
      downloadError = 'Gerenciador de downloads indisponível.';
    } finally {
      _refreshFuture = null;
      notifyListeners();
    }
  }

  void cancelDownload() {
    unawaited(_cancelDownload());
  }

  Future<void> _cancelDownload() async {
    if (_changingDownload) return;
    _changingDownload = true;
    try {
      final data = await _native.invokeMapMethod<String, dynamic>('downloadCancel');
      if (data != null) _applyDownload(data);
      downloadError = null;
      downloadMessage = null;
    } catch (error) {
      downloadError = error is PlatformException ? error.message : 'Não foi possível cancelar.';
    } finally {
      _changingDownload = false;
      notifyListeners();
    }
  }

  Future<void> download(UaiSentinelaGitHubRelease release) async {
    if (downloading || readyToInstall || _changingDownload ||
        status != UaiSentinelaUpdateStatus.available ||
        !identical(latest, release)) {
      return;
    }
    if (!release.hasDownloadableApk) {
      downloadError = 'Esta Release não tem APK compatível verificável para download interno.';
      notifyListeners();
      return;
    }
    _changingDownload = true;
    downloading = true;
    downloadState = 'queued';
    downloadedBytes = 0;
    totalBytes = release.size;
    speedBytesPerSecond = 0;
    _progressAt = null;
    downloadError = null;
    notifyListeners();
    try {
      final data = await _native.invokeMapMethod<String, dynamic>('downloadStart', {
        'tag': release.tag, 'name': release.assetName, 'sha256': release.sha256Digest,
        'size': release.size, 'wifiOnly': wifiOnly,
      });
      if (data == null) throw const FormatException('Resposta vazia do Android');
      _applyDownload(data);
    } catch (error) {
      downloading = false;
      downloadState = 'failed';
      downloadError = error is PlatformException ? error.message : 'Não foi possível iniciar o download.';
    } finally {
      _changingDownload = false;
      notifyListeners();
    }
  }

  Future<String> install() async {
    final release = latest;
    final hash = release?.sha256Digest;
    if (status != UaiSentinelaUpdateStatus.available ||
        downloading || _changingDownload || !readyToInstall || release == null || hash == null) {
      return 'Nenhum APK verificado está disponível.';
    }
    _changingDownload = true;
    notifyListeners();
    try {
      final result = await _native.invokeMethod<String>('install', {
        'expectedBuild': release.build,
        'sha256': hash,
      });
      return switch (result) {
        'permission_required' => 'Autorize o Uai Sentinela a instalar atualizações nas configurações do Android e toque em Instalar novamente.',
        'installer_opened' => 'Instalador aberto. Confirme a atualização no Android.',
        _ => 'Não foi possível iniciar o instalador Android.',
      };
    } on PlatformException catch (error) {
      return error.message ?? 'APK rejeitado pelo Android. Confira assinatura e versão.';
    } catch (_) {
      return 'Não foi possível abrir o instalador Android.';
    } finally {
      _changingDownload = false;
      notifyListeners();
    }
  }

  Future<void> openRelease(String tag) async {
    try {
      await _native.invokeMethod<void>('openRelease', {'tag': tag});
    } on PlatformException catch (error) {
      downloadError = error.message;
      notifyListeners();
    } on MissingPluginException {
      downloadError = 'Navegador indisponível.';
      notifyListeners();
    }
  }

  Future<void> openReleases() async {
    await _native.invokeMethod<void>('openReleases');
  }
}

