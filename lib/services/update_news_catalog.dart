import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.476', build: 476);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.476', build: 476),
      changes: <String>[
        'Diálogos da HOME, páginas, pastas e seleção de aplicativos com tema compartilhado.',
        'Menus de toque prolongado com ícones e tema claro ou escuro.',
        'Tema Flutter com diálogos e menus mais consistentes.',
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
