import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.398', build: 398);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.398', build: 398),
      changes: <String>[
        'Histórico de versões reorganizado em componentes menores, preservando a ordem e os textos existentes.',
        'Widgets auxiliares da tela de mapas separados por responsabilidade, sem mudança de comportamento.',
        'Documentação de manutenção indexada e contratos de versão sincronizados; integração online continua adiada.',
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
