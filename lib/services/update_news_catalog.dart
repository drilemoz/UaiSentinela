import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.390', build: 390);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.390', build: 390),
      changes: <String>[
        'Novo módulo Meu celular com leitura local avançada de bateria.',
        'Corrente líquida com sinal preservado e potência no terminal da bateria.',
        'Leitura sob demanda, sem novos serviços ou permissões; integração remota em etapas futuras.',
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
