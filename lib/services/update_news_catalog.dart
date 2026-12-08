import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.490', build: 490);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.490', build: 490),
      changes: <String>[
        'Gaveta compacta com busca expansível por ícone e paginação acima da grade.',
        'Remoção da seta inferior da gaveta, preservando a navegação e liberando espaço.',
        'Edição direta dos widgets encaixados com contorno, arraste, redimensionamento e confirmação.',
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
