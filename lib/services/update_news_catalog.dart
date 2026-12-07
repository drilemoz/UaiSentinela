import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.412', build: 412);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.412', build: 412),
      changes: <String>[
        'Carrega nomes e componentes dos aplicativos antes dos ícones; ícones são solicitados somente pelas células exibidas.',
        'Cache de ícones limitado a 4 MiB, com fila limitada e proteção contra células recicladas.',
        'Reaproveita a lista ao retomar, invalida por mudanças de pacotes e libera cache sob pressão de memória.',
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
