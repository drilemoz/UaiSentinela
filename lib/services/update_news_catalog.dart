import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.418', build: 418);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.418', build: 418),
      changes: <String>[
        'Tela inicial redesenhada com cartão de relógio, fundo em degradê e feedback de toque.',
        'Estilos Painel e Compacto, com adaptação automática em janelas baixas.',
        'Controles superiores roláveis e limitados à altura disponível, preservando espaço para a grade.',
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
