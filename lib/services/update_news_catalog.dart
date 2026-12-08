import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.501', build: 501);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.501', build: 501),
      changes: <String>[
        'Configurações reorganizadas, categorias descritivas e central de atualização e backup.',
        'Download de atualização em segundo plano pelo Android, com progresso, cancelamento e opção Wi-Fi.',
        'Recuperação do download após reabertura, validação de tamanho, SHA-256, versão, pacote e assinatura antes da instalação.',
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
