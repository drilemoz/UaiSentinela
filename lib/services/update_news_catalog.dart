import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.387', build: 387);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.387', build: 387),
      changes: <String>[
        'Corrigidos os quatro avisos de API obsoleta nos mapas do build Android 1.',
        'Migradas as atribuições para ExpandableAttributionLayer do flutter_map 8.4.0, preservando os créditos OpenStreetMap.',
        'Mantidos o Flutter Analyze rigoroso, o identificador Android e o atualizador.',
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
