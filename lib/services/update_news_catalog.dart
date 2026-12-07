import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.434', build: 434);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.434', build: 434),
      changes: <String>[
        'Gaveta de aplicativos fixa no centro do dock, com quatro posições para atalhos.',
        'Dock transparente por padrão, com espaçamentos uniformes e sem segunda barra na HOME.',
        'Preservação dos atalhos existentes, gestos, personalização e acesso à gaveta com dock oculto.',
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
