import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.505', build: 505);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.505', build: 505),
      changes: <String>[
        'Corrigida a altura das células ao abrir a gaveta de aplicativos, antes de exibir a primeira página.',
        'A grade normal é recalculada após o layout definitivo; a pesquisa mantém seu próprio espaçamento.',
        'Preservados os módulos, atalhos, pastas, dock e as opções de aparência.',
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
