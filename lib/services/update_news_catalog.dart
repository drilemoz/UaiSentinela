import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.455', build: 455);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.455', build: 455),
      changes: <String>[
        'Pareamento manual com AL Sistemas 3.0.87 via convite de uso único.',
        'Credencial individual protegida pelo Android Keystore e vinculada ao endereço HTTPS.',
        'Consulta autenticada de capacidades; sem envio de telemetria ou tarefas em segundo plano.',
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
