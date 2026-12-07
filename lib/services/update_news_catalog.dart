import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.448', build: 448);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.448', build: 448),
      changes: <String>[
        'Corrige unnecessary_underscores da análise estática do APK 31 sem relaxar o workflow.',
        'AL Sistemas usa o mesmo painel nativo nas configurações gerais e na HOME, com identidade local preservada.',
        'Endereço HTTPS do servidor salvo localmente, sem transmissão ou autenticação automática.',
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
