import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.590', build: 590);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.590', build: 590),
      changes: <String>[
        'Widgets, relógio e gestos com cabeçalhos e margens padronizados, preservando edição e preferências.',
        'Centrais nativas de relógio, energia e AL Sistemas com controles fixos e cartões alinhados ao tema.',
        'Meu celular e telas relacionadas com cabeçalho comum e métricas adaptáveis ao tamanho da fonte.',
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
