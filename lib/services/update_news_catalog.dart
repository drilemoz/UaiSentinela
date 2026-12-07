import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.427', build: 427);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.427', build: 427),
      changes: <String>[
        'Arraste de atalhos da área de trabalho ou dock para pastas existentes, preservando a origem.',
        'Alvo Nova pasta no modo Organizar, com confirmação de nome antes de gravar.',
        'Seletores diretos de aplicativos no dock e nas pastas, respeitando limites e duplicidades.',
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
