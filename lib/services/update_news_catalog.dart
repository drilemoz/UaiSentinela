import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.479', build: 479);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.479', build: 479),
      changes: <String>[
        'Grade da gaveta calcula linhas efetivas, com modo automático e compactação adaptativa.',
        'Sete menus antigos migrados para listas de ações compartilhadas; seletores longos em formato vertical.',
        'Preferências, rotas, integração AL Sistemas, SDK 36, dependências e workflow preservados.',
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
