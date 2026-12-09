import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.545', build: 545);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.545', build: 545),
      changes: <String>[
        'Consolidação dos gestos: coordenadas compartilhadas para toques e arrastes, cancelamento seguro de soltura deslocada e diagnóstico consistente da área.',
        'Refatoração do estado visual pressionado e conferência das posições salvas da HOME e dock em memória após arrastar.',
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
