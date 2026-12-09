import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.597', build: 597);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.597', build: 597),
      changes: <String>[
        'Diálogos de confirmação e formulários finitos com rolagem para fontes ampliadas e telas pequenas.',
        'Tema compartilhado também na entrada QR; popups, filtros e controles de câmera alinhados aos tokens visuais.',
        'Editor de altura dos widgets externos com rolagem, preservando ações, dados e serviços.',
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
