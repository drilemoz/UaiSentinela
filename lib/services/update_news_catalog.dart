import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.410', build: 410);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.410', build: 410),
      changes: <String>[
        'Central nativa de atualizações no launcher, com consulta manual e aviso ao retomar.',
        'Seleção por ABI, download manual cancelável e verificação de tamanho e SHA-256.',
        'Instalação manual com verificação de pacote, versão e assinatura; fluxo Flutter preservado.',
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
