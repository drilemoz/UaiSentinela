import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.453', build: 453);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.453', build: 453),
      changes: <String>[
        'Corrigida a referência ao adaptador da HOME no clique de célula vazia.',
        'Utilizada a chamada nativa setStackFromBottom para manter a grade junto ao dock.',
        'Preservadas as opções de personalização e a integração existente.',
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
