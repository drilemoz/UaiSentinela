import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.401', build: 401);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.401', build: 401),
      changes: <String>[
        'Percentual da bateria exibido por padrão no ícone da notificação do monitoramento local.',
        'Previsão de tempo até 100% ou 0% na notificação e na tela Meu celular, calculada com dados reais de bateria.',
        'Novo ícone adaptativo com escudo e margem interna de segurança, preservado no bootstrap Android.',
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
