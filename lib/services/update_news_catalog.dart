import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.436', build: 436);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.436', build: 436),
      changes: <String>[
        'Relógio interno maior, móvel por arraste e com ajuste de tamanho e posição.',
        'Remoção e restauração do relógio com preferências persistentes e backup local.',
        'Área reservada sem sobreposição de atalhos; dock e posições lógicas preservados.',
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
