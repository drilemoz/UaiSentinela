import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.473', build: 473);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.473', build: 473),
      changes: <String>[
        'Pacote de ícones separado do dock, com prévia de até três aplicativos.',
        'Central de nomes dos aplicativos com pesquisa e ícones originais; relógio em Widgets.',
        'Seletores mais compactos e restauração independente das quatro áreas de aparência.',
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
