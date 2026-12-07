import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.475', build: 475);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.475', build: 475),
      changes: <String>[
        'Gestos com setas, ação atual e seletor de ações temático.',
        'Restauração de gestos em rascunho, aplicada somente ao salvar.',
        'Ajuda de comportamento e menu alternativo de ações dos aplicativos padronizado.',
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
