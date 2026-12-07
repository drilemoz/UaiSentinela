import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.470', build: 470);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.470', build: 470),
      changes: <String>[
        'Configurações do launcher com pesquisa por categoria e opção, sem depender de acentos.',
        'Menu nativo compacto com ajuda contextual, ícones e navegação por categorias.',
        'Componentes visuais reutilizáveis com tema e cores compartilhados; integração AL Sistemas preservada.',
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
