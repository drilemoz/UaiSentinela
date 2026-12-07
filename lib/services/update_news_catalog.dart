import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.450', build: 450);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.450', build: 450),
      changes: <String>[
        'Remove a interface antiga de backup da HOME, preservando o motor e a leitura de arquivos legados.',
        'Remove o download nativo desativado e a entrada de instalação antiga, mantendo o atualizador geral e suas verificações.',
        'Preserva navegação, telemetria, monitoramento de bateria e configurações existentes.',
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
