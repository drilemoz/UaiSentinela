import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.497', build: 497);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.497', build: 497),
      changes: <String>[
        'Pastas com miniaturas de até quatro aplicativos e contador de atalhos.',
        'Abertura em grade com busca, animação discreta e opção de lista.',
        'Ordenação interna por posição sem alterar favoritos ou dock; SDK 36 e integração AL Sistemas mantidos.',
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
