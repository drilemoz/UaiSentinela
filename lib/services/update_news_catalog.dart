import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.403', build: 403);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.403', build: 403),
      changes: <String>[
        'Separados os componentes de clima, etapas e preparação offline do planejamento e os widgets de localização do mapa.',
        'Resultados assíncronos antigos não sobrescrevem edições recentes da viagem.',
        'Contratos de regressão e documentação atualizados, sem novas funcionalidades.',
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
