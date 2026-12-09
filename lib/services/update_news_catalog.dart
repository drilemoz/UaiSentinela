import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.538', build: 538);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.538', build: 538),
      changes: <String>[
        'Toques físicos nos ícones da HOME desktop e gaveta passam por um controlador único, com proteção contra clique duplicado e alvo alterado.',
        'Abertura de aplicativos com controle de solicitações e atualização do catálogo após falha; gestos e abertura modularizados.',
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
