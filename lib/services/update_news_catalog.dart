import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.515', build: 515);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.515', build: 515),
      changes: <String>[
        'Corrigida a construção da condição climática opcional na central do relógio, eliminando o lint que bloqueou o build 66.',
        'Preservadas a previsão, a bateria, o AL Sistemas e as correções de gestos; análise rigorosa do Flutter mantida.',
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
