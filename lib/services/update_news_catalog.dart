import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.425', build: 425);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.425', build: 425),
      changes: <String>[
        'Gaveta com pesquisa compacta, retorno à tela inicial e limpeza da busca.',
        'Pesquisa local por nome ou pacote, sem distinção de maiúsculas e acentos, mantendo a ordem alfabética.',
        'Índice A–Z, contagem de resultados e rolagem rápida; atualização da busca sem reconstruir o dock ou as pastas.',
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
