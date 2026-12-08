import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.500', build: 500);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.500', build: 500),
      changes: <String>[
        'Antecipação de ícones e cache adaptativo, sem ícone genérico durante a carga normal.',
        'Gaveta sem indicador de páginas; navegação lateral e índice alfabético preservados.',
        'Pesquisa vertical com ícones e rótulos em tamanho fixo; SDK 36 e integração AL Sistemas mantidos.',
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
