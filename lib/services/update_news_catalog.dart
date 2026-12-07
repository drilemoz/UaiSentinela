import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.435', build: 435);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.435', build: 435),
      changes: <String>[
        'Movimentação direta dos ícones na área de trabalho, sem ativar o modo Organizar.',
        'Posições livres na grade invisível, troca de ícones e espaçamentos verticais mais compactos.',
        'Preservação das posições salvas, ações de atalhos, acessibilidade e dock central.',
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
