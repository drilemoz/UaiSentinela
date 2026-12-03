import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.386', build: 386);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.386', build: 386),
      changes: <String>[
        'Identidade pública Uai Sentinela e pacote Android alsistemas.uaisentinela, sem migração de instalações anteriores.',
        'Atualizador, APKs e diretório UaiSentinela; repositório drilemoz/UaiSentinela.',
        'Documentação, testes, canais nativos, protocolos e metadados sincronizados com a nova identidade.',
      ],
    ),
  ]);

  UpdateRelease? releaseFor(AppBuildVersion installed) {
    for (final release in releases) {
      if (release.version == installed) return release;
    }
    return null;
  }
}
