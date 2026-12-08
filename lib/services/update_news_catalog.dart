import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.511', build: 511);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.511', build: 511),
      changes: <String>[
        'Ícones rasterizados no tamanho físico de cada superfície, com cache por componente e resolução.',
        'Pacotes de ícones usam a resolução codificada de imagens PNG, WebP e JPEG sem escala de densidade prévia.',
        'Imagens pessoais em PNG sem perdas, com limite de 512 pixels e preservação de proporções e transparência.',
        'HOME, gaveta, dock e prévias de pastas preservam tamanhos configurados sem máscaras adicionais.',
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
