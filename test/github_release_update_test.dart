import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/services/github_release_update_service.dart';

void main() {
  const repository = UaiSentinelaGitHubReleasePolicy.repository;
  const validHash = 'sha256:0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef';

  Map<String, Object?> release({
    String tag = 'v1.0.368+368',
    String? filename,
    String? assetUrl,
    int size = 5000000,
    String? digest = validHash,
    bool draft = false,
    String state = 'uploaded',
  }) {
    final name = filename ?? 'UaiSentinela-v1.0.368+368-universal.apk';
    return {
      'tag_name': tag,
      'draft': draft,
      'body': 'Atualização de testes',
      'assets': [{
        'name': name,
        'size': size,
        'state': state,
        'digest': digest,
        'browser_download_url': assetUrl ??
            'https://github.com/$repository/releases/download/$tag/$name',
      }],
    };
  }

  test('sem ABI informada seleciona APK universal mais novo publicado', () {
    final data = jsonEncode([
      release(tag: 'v1.0.367+367', filename: 'UaiSentinela-v1.0.367+367-universal.apk'),
      release(),
    ]);
    final found = UaiSentinelaGitHubReleasePolicy.newest(data,
        installedVersion: '1.0.367', installedBuild: 367);
    expect(found?.build, 368);
    expect(found?.sha256Digest, validHash.substring(7));
  });

  test('não oferece versão instalada ou antiga', () {
    final data = jsonEncode([release(tag: 'v1.0.366+366',
        filename: 'UaiSentinela-v1.0.366+366-universal.apk')]);
    expect(UaiSentinelaGitHubReleasePolicy.newest(data,
        installedVersion: '1.0.367', installedBuild: 367), isNull);
  });

  test('recusa outro repositório, arquivo ou arquitetura', () {
    final wrongHost = release(assetUrl:
        'https://attacker.example/invalid.apk');
    final wrongAbi = release(filename: 'UaiSentinela-v1.0.368+368-arm64-v8a.apk');
    final wrongState = release(state: 'new');
    final found = UaiSentinelaGitHubReleasePolicy.newest(
        jsonEncode([wrongHost, wrongAbi, wrongState]),
        installedVersion: '1.0.367', installedBuild: 367);
    expect(found?.build, 368);
    expect(found?.downloadUrl, isNull); // mostra novidade sem permitir APK inseguro
    expect(found?.hasDownloadableApk, isFalse);
  });

  test('não oferece rascunho, tag inválida nem tamanho abusivo', () {
    final bad = jsonEncode([
      release(draft: true),
      release(tag: 'other-tag'),
      release(size: UaiSentinelaGitHubReleasePolicy.maxApkBytes + 1),
    ]);
    final found = UaiSentinelaGitHubReleasePolicy.newest(bad,
        installedVersion: '1.0.367', installedBuild: 367);
    expect(found?.build, 368);
    expect(found?.hasDownloadableApk, isFalse);
  });

  test('sem SHA-256 mostra release mas bloqueia download interno', () {
    final found = UaiSentinelaGitHubReleasePolicy.newest(jsonEncode([release(digest: null)]),
        installedVersion: '1.0.367', installedBuild: 367);
    expect(found, isNotNull);
    expect(found?.sha256Digest, isNull);
    expect(found?.hasDownloadableApk, isFalse);
  });

  test('não confunde troca de major menor patch e build', () {
    final candidate = release(tag: 'v1.0.368+300', filename: 'UaiSentinela-v1.0.368+300-universal.apk');
    expect(UaiSentinelaGitHubReleasePolicy.newest(jsonEncode([candidate]),
        installedVersion: '1.0.367', installedBuild: 367), isNull);
  });
  test('versão nova sem APK universal não é confundida com atualizado', () {
    final candidate = release(filename: 'UaiSentinela-v1.0.368+368-arm64-v8a.apk');
    final found = UaiSentinelaGitHubReleasePolicy.newest(jsonEncode([candidate]),
        installedVersion: '1.0.367', installedBuild: 367);
    expect(found?.tag, 'v1.0.368+368');
    expect(found?.downloadUrl, isNull);
    expect(found?.hasDownloadableApk, isFalse);
  });

  test('APK universal acima do limite não apaga detecção da nova versão', () {
    final candidate = release(size: UaiSentinelaGitHubReleasePolicy.maxApkBytes + 1);
    final found = UaiSentinelaGitHubReleasePolicy.newest(jsonEncode([candidate]),
        installedVersion: '1.0.367', installedBuild: 367);
    expect(found?.build, 368);
    expect(found?.downloadUrl, isNull);
  });

  test('APK universal grande dentro do limite é aceito com SHA-256', () {
    final candidate = release(size: 450 * 1024 * 1024);
    final found = UaiSentinelaGitHubReleasePolicy.newest(jsonEncode([candidate]),
        installedVersion: '1.0.367', installedBuild: 367);
    expect(found?.hasDownloadableApk, isTrue);
  });

  const arm64 = 'UaiSentinela-v1.0.368+368-arm64-v8a.apk';
  const arm32 = 'UaiSentinela-v1.0.368+368-armeabi-v7a.apk';
  const x64 = 'UaiSentinela-v1.0.368+368-x86_64.apk';

  UaiSentinelaGitHubRelease? select(List<Map<String, Object?>> candidates,
      List<String> abis) {
    final combined = release();
    combined['assets'] = candidates.expand((candidate) =>
        candidate['assets'] as List).toList();
    return UaiSentinelaGitHubReleasePolicy.newest(jsonEncode([combined]),
        installedVersion: '1.0.367', installedBuild: 367, supportedAbis: abis);
  }

  test('ARM64 tem prioridade mesmo com universal publicado primeiro', () {
    final found = select([release(), release(filename: arm32),
      release(filename: arm64, size: 170000000)], ['arm64-v8a', 'armeabi-v7a']);
    expect(found?.assetName, arm64);
    expect(found?.architectureLabel, 'ARM64 (64 bits)');
    expect(found?.size, 170000000);
  });

  test('ARM32 nunca seleciona ARM64 incompatível', () {
    final found = select([release(filename: arm64), release(filename: arm32)],
        ['armeabi-v7a']);
    expect(found?.assetName, arm32);
  });

  test('x86_64 usa a arquitetura indicada pelo Android', () {
    final found = select([release(filename: arm64), release(), release(filename: x64)],
        ['x86_64']);
    expect(found?.assetName, x64);
  });

  test('segunda ABI compatível precede universal quando primeira está ausente', () {
    final found = select([release(), release(filename: arm32)],
        ['arm64-v8a', 'armeabi-v7a']);
    expect(found?.assetName, arm32);
  });

  test('digest inválido na ABI preferida permite universal verificável', () {
    final found = select([release(filename: arm64, digest: 'sha256:bad'), release()],
        ['arm64-v8a']);
    expect(found?.architecture, 'universal');
    expect(found?.hasDownloadableApk, isTrue);
  });

  test('ABI desconhecida ou lista vazia usa somente universal', () {
    for (final abis in [<String>[], ['riscv64'], ['../arm64-v8a']]) {
      final found = select([release(filename: arm64), release()], abis);
      expect(found?.architecture, 'universal');
    }
  });

  test('URL inválida na ABI preferida não impede reserva válida', () {
    final found = select([release(filename: arm64,
        assetUrl: 'https://example.com/$arm64'), release()], ['arm64-v8a']);
    expect(found?.architecture, 'universal');
    expect(found?.hasDownloadableApk, isTrue);
  });

  test('nenhum ativo compatível com SHA-256 mantém aviso e bloqueia download', () {
    final found = select([release(filename: arm64, digest: null),
      release(filename: x64)], ['arm64-v8a']);
    expect(found?.build, 368);
    expect(found?.assetName, arm64);
    expect(found?.hasDownloadableApk, isFalse);
  });

  test('release mais nova sem APK compatível não oferece release antiga', () {
    final found = UaiSentinelaGitHubReleasePolicy.newest(jsonEncode([
      release(filename: arm64),
      release(tag: 'v1.0.369+369', filename: 'UaiSentinela-v1.0.369+369-x86_64.apk'),
    ]), installedVersion: '1.0.367', installedBuild: 367,
        supportedAbis: ['arm64-v8a']);
    expect(found?.build, 369);
    expect(found?.hasDownloadableApk, isFalse);
  });

  test('histórico ordena builds reais, ignora drafts e prereleases, preserva ausência de notas', () {
    final items = UaiSentinelaGitHubReleasePolicy.history(jsonEncode([
      {...release(tag: 'v1.0.580+580'), 'body': 'Correção intermediária'},
      {...release(tag: 'v1.0.581+581'), 'body': null},
      {...release(tag: 'v1.0.582+582'), 'prerelease': true},
      release(tag: 'v1.0.583+583', draft: true),
    ]));
    expect(items.map((item) => item.build), [581, 580]);
    expect(items.first.notes, isEmpty);
    expect(items.first.notesSummary, 'Sem descrição publicada.');
    expect(items.last.notesSummary, 'Correção intermediária');
  });

  test('resposta de erro JSON não indica aplicativo atualizado', () {
    expect(() => UaiSentinelaGitHubReleasePolicy.newest('{"message":"rate limited"}'), throwsFormatException);
  });

  test('resumo de release antiga não exibe URL de comparação e preserva notas brutas', () {
    const raw = 'Full Changelog: https://github.com/drilemoz/UaiSentinela/compare/v1...v2';
    final items = UaiSentinelaGitHubReleasePolicy.history(jsonEncode([
      {...release(tag: 'v1.0.575+575'), 'body': raw},
      {...release(tag: 'v1.0.581+581'), 'body': 'Correção real\n$raw'},
    ]));
    expect(items.first.notesSummary, 'Correção real');
    expect(items.last.notes, raw);
    expect(items.last.notesForReading, isEmpty);
    expect(items.last.notesSummary, 'Consultar alterações no GitHub.');
  });

}
