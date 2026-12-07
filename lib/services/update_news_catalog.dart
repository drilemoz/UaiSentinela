import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.429', build: 429);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.429', build: 429),
      changes: <String>[
        'Área de trabalho sem botões fixos de adição e ajustes, com relógio removível e dock inicial.',
        'Arraste local da gaveta para a área de trabalho, dock e pastas, com proteção dos atalhos existentes.',
        'Configurações em categorias e nomes personalizados por componente, com restauração do nome original.',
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
