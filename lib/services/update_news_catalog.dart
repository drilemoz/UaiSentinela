import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.406', build: 406);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.406', build: 406),
      changes: <String>[
        'Tela inicial nativa com favoritos persistentes e gaveta separada de aplicativos, sem o nome do aplicativo no topo.',
        'Toque prolongado para fixar, remover ou abrir informações do aplicativo; botão Voltar retorna ao início.',
        'Configurações de launcher, bateria e módulos Flutter preservados; sem novas permissões ou dependências.',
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
