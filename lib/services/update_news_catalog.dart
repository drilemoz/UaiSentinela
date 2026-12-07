import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.440', build: 440);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.440', build: 440),
      changes: <String>[
        'Relatórios do launcher não aparecem após minimizar a HOME.',
        'Diagnóstico distingue instâncias simultâneas e registra o horário real dos eventos.',
        'Revisão de regressões e roteiro de teste de aplicativos recentes no Android 12.',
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
