import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.474', build: 474);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.474', build: 474),
      changes: <String>[
        'Widgets internos com interruptores, contador e limite de quatro atalhos.',
        'Relógio com controle de visibilidade, posição e tamanho em diálogos temáticos.',
        'Dock com seleção pesquisável por ícone e nome; gestão de widgets externos com visual unificado.',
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
