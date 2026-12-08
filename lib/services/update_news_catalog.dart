import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.488', build: 488);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.488', build: 488),
      changes: <String>[
        'Widgets externos por página ou compartilhados entre todas as páginas da HOME.',
        'Largura horizontal de 25% a 100% e alinhamento individual, respeitando os limites do provedor.',
        'Migração do registro local sem alterar IDs, altura ou ordem dos widgets existentes.',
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
