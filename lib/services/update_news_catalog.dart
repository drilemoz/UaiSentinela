import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.459', build: 459);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.459', build: 459),
      changes: <String>[
        'Compartilhamento manual e opcional de conectividade com AL Sistemas.',
        'Tipo de rede, validação da internet, rede tarifada e banda estimada pelo Android.',
        'Sinal Wi-Fi quando disponível; sem teste de velocidade ou identificadores.',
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
