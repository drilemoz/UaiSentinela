import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.469', build: 469);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.469', build: 469),
      changes: <String>[
        'Central AL Sistemas compacta, com ajuda contextual e ações lado a lado.',
        'Aplicativos com ícones, busca, filtros e revisão antes do envio.',
        'Sincronização imediata autorizada e intervalos de 5 e 10 minutos quando aceitos pelo painel.',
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
