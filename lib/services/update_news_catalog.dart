import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.482', build: 482);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.482', build: 482),
      changes: <String>[
        'Margens laterais e verticais da área de trabalho configuráveis de 0 a 24 dp, com opção Automático.',
        'A grade, o relógio e o dock respeitam as margens e as áreas reservadas pelo Android.',
        'Preferências preservadas no backup e na restauração exclusiva da HOME.',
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
