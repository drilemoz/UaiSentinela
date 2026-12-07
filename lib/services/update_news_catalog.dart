import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.426', build: 426);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.426', build: 426),
      changes: <String>[
        'Grade de 24 posições por página, com espaços vazios e organização persistente.',
        'Arraste para uma posição vazia ou troca entre ícones existentes no modo Organizar.',
        'Migração dos favoritos anteriores sem perda de atalhos; adição em posição escolhida.',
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
