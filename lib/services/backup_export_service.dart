import 'dart:convert';
import 'dart:io';

import 'package:flutter/services.dart';
import 'package:path_provider/path_provider.dart';

import 'app_settings_service.dart';
import 'appearance_settings_service.dart';
import 'native_platform_service.dart';
import 'event_history_service.dart';

class BackupExportService {
  const BackupExportService();

  static const _channel = MethodChannel('uaisentinela/settings_backup');
  static const maxBytes = 2 * 1024 * 1024;

  Future<String> createSettingsBackup() async {
    final root = await getApplicationDocumentsDirectory();
    final dir = Directory('${root.path}${Platform.pathSeparator}exports');
    await dir.create(recursive: true);
    final stamp = _stamp(DateTime.now());
    final file = File('${dir.path}${Platform.pathSeparator}monitor_backup_$stamp.json');
    final payload = await AppSettingsService.instance.exportPortableProfile();
    final appearance = await AppearanceSettingsService.instance.exportPortableAppearance();
    final home = Platform.isAndroid
        ? await _channel.invokeMethod<String>('snapshotHome')
        : null;
    if (Platform.isAndroid && home == null) {
      throw const FormatException('Não foi possível copiar a HOME.');
    }
    final bytes = utf8.encode(jsonEncode(<String, Object?>{
      'schema': 2,
      'format': 'uaisentinela-settings',
      'createdAt': DateTime.now().toIso8601String(),
      'profile': payload,
      'appearance': appearance,
      if (home != null) 'launcher': jsonDecode(home),
    }));
    if (bytes.length > maxBytes) {
      throw const FormatException('Backup maior que 2 MiB.');
    }
    final temporary = File('${file.path}.tmp');
    await temporary.writeAsBytes(bytes, flush: true);
    await temporary.rename(file.path);
    return file.path;
  }

  Future<String?> exportSettingsBackup() async {
    final path = await createSettingsBackup();
    return NativePlatformService.instance.saveBytesWithPicker(
      fileName: path.split(Platform.pathSeparator).last,
      mimeType: 'application/json',
      bytes: await File(path).readAsBytes(),
    );
  }

  Future<Uint8List?> pickSettingsBackup() =>
      _channel.invokeMethod<Uint8List>('pickBackup');

  Future<void> restoreSettingsBackup(String path) async {
    final file = File(path);
    if (await file.length() > maxBytes) {
      throw const FormatException('Backup maior que 2 MiB.');
    }
    await restoreSettingsBytes(await file.readAsBytes());
  }

  Future<void> restoreSettingsBytes(Uint8List bytes) async {
    if (bytes.isEmpty || bytes.length > maxBytes) {
      throw const FormatException('Arquivo vazio ou maior que 2 MiB.');
    }
    final decoded = jsonDecode(utf8.decode(bytes));
    if (decoded is! Map<String, dynamic>) {
      throw const FormatException('Backup inválido.');
    }
    final schema = decoded['schema'];
    final format = decoded['format'];
    Map<String, dynamic>? profile;
    Map<String, dynamic>? appearance;
    String? home;
    if (schema == 1 && format == 'uaisentinela-launcher') {
      home = jsonEncode(decoded);
    } else if (schema == 1 && format == null) {
      profile = _requireMap(decoded['profile']);
    } else if (schema == 2 && format == 'uaisentinela-settings') {
      profile = _requireMap(decoded['profile']);
      appearance = _requireMap(decoded['appearance']);
      if (decoded.containsKey('launcher')) {
        home = jsonEncode(_requireMap(decoded['launcher']));
      } else if (Platform.isAndroid) {
        throw const FormatException('HOME ausente no backup geral.');
      }
    } else {
      throw const FormatException('Formato ou versão de backup incompatível.');
    }
    // Validate every included section before applying any change.
    if (profile != null) {
      await AppSettingsService.instance.validatePortableProfile(profile);
    }
    if (appearance != null) {
      AppearanceSettingsService.validatePortableAppearance(appearance);
    }
    if (home != null) {
      if (!Platform.isAndroid ||
          await _channel.invokeMethod<bool>('validateHome', {'json': home}) != true) {
        throw const FormatException('Backup da HOME incompatível.');
      }
    }
    // Separate persistence engines cannot provide a single disk transaction.
    // The native HOME engine rolls back its own sections if a commit fails.
    try {
      if (profile != null) {
        await AppSettingsService.instance.importPortableProfile(profile);
      }
      if (appearance != null) {
        await AppearanceSettingsService.instance.importPortableAppearance(appearance);
      }
      if (home != null &&
          await _channel.invokeMethod<bool>('restoreHome', {'json': home}) != true) {
        throw StateError('Falha ao aplicar a HOME.');
      }
    } catch (_) {
      throw StateError('Restauração interrompida; algumas seções podem ter sido aplicadas. Confira as configurações.');
    }
  }

  Map<String, dynamic> _requireMap(Object? value) {
    if (value is! Map<String, dynamic>) {
      throw const FormatException('Seção ausente ou inválida.');
    }
    return value;
  }

  Future<List<String>> listSettingsBackups() async {
    final root = await getApplicationDocumentsDirectory();
    final dir = Directory('${root.path}${Platform.pathSeparator}exports');
    if (!await dir.exists()) return const <String>[];
    final files = <File>[];
    await for (final entity in dir.list(followLinks: false)) {
      if (entity is File && entity.path.endsWith('.json') && entity.path.split(Platform.pathSeparator).last.startsWith('monitor_backup_')) {
        files.add(entity);
      }
    }
    files.sort((a, b) => b.path.compareTo(a.path));
    return files.map((file) => file.path).toList(growable: false);
  }

  Future<String> exportEvents({DateTime? since}) async {
    final history = EventHistoryService.instance;
    await history.initialize();
    final root = await getApplicationDocumentsDirectory();
    final dir = Directory('${root.path}${Platform.pathSeparator}exports${Platform.pathSeparator}eventos_${_stamp(DateTime.now())}');
    await dir.create(recursive: true);
    final mediaDir = Directory('${dir.path}${Platform.pathSeparator}midia');
    await mediaDir.create(recursive: true);
    final exported = <Map<String, Object?>>[];
    for (final event in history.events.where((event) => since == null || !event.createdAt.isBefore(since))) {
      final item = Map<String, Object?>.from(event.toJson());
      item['snapshotPath'] = await _copyMedia(event.snapshotPath, mediaDir);
      item['clipPath'] = await _copyMedia(event.clipPath, mediaDir);
      exported.add(item);
    }
    await File('${dir.path}${Platform.pathSeparator}eventos.json').writeAsString(
      const JsonEncoder.withIndent('  ').convert(exported),
      flush: true,
    );
    return dir.path;
  }

  Future<String?> _copyMedia(String? path, Directory destination) async {
    if (path == null || path.isEmpty) return null;
    final source = File(path);
    if (!await source.exists()) return null;
    final name = path.split(Platform.pathSeparator).last;
    final target = File('${destination.path}${Platform.pathSeparator}$name');
    await source.copy(target.path);
    return 'midia${Platform.pathSeparator}$name';
  }

  String _stamp(DateTime value) => '${value.year.toString().padLeft(4, '0')}${value.month.toString().padLeft(2, '0')}${value.day.toString().padLeft(2, '0')}_${value.hour.toString().padLeft(2, '0')}${value.minute.toString().padLeft(2, '0')}${value.second.toString().padLeft(2, '0')}';
}
