import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.542', build: 542);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.542', build: 542),
      changes: <String>[
        'Arraste direto da tela inicial, gaveta e dock sem ativar o modo de organização; posições da HOME preservam células livres.',
        'Toque e pressão prolongada do dock usam o controlador compartilhado; diagnóstico distingue início, resultado e cancelamento do arraste.',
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
