import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.433', build: 433);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.433', build: 433),
      changes: <String>[
        'Abertura de aplicativos pela API oficial do launcher Android.',
        'Proteção contra toques duplicados e reconstruções redundantes ao retornar à HOME.',
        'Diagnóstico de foco, tarefas e pressão de memória sem identificar aplicativos externos.',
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
