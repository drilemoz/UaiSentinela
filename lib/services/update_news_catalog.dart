import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.451', build: 451);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.451', build: 451),
      changes: <String>[
        'Gaveta com grade vertical, horizontal por páginas e lista vertical.',
        'Personalização de tamanho dos ícones, linhas, colunas e pacotes de ícones instalados.',
        'Grade da HOME começa junto ao dock; posições lógicas e backups preservados.',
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
