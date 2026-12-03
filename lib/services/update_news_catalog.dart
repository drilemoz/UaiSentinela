import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.389', build: 389);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.389', build: 389),
      changes: <String>[
        'APKs release separados por arquitetura, sem download agrupado.',
        'Publicação dos quatro APKs individuais no GitHub Releases, com assinatura permanente obrigatória.',
        'Verificação das bibliotecas nativas e do limite de tamanho antes de publicar.',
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
