import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.419', build: 419);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.419', build: 419),
      changes: <String>[
        'Suporte a um widget externo do Android na área rolável da tela inicial.',
        'Seleção de provedores, autorização e configuração pelo sistema, com remoção e três alturas.',
        'Persistência local do vínculo, limpeza de IDs órfãos e escuta limitada ao ciclo visível do launcher.',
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
