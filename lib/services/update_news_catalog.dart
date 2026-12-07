import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.477', build: 477);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.477', build: 477),
      changes: <String>[
        'Seletor compartilhado de aplicativos com ícones, nomes, pesquisa e seleção múltipla na HOME.',
        'Pastas com pesquisa e remoção por identificador interno, sem exibir nomes de pacote.',
        'Widgets externos com pesquisa e contador; prévias associadas ao provedor original.',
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
