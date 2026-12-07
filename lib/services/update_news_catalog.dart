import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.413', build: 413);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.413', build: 413),
      changes: <String>[
        'Modo Organizar na tela inicial, com arraste dos favoritos e do dock.',
        'Reordenação persistente e cópia entre favoritos e dock, respeitando os limites de cada área.',
        'Menu de ações preservado; arrastes locais cancelados ao sair do modo ou mudar a lista de aplicativos.',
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
