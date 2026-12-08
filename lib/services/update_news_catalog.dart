import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.484', build: 484);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.484', build: 484),
      changes: <String>[
        'Menu de toque prolongado com opção Desinstalar aplicativo e confirmação do Android.',
        'Segure e solte para abrir ações ou mantenha pressionado e arraste para mover o atalho.',
        'Escolha explícita de célula livre ou troca de posição na HOME, sem alterar os demais atalhos.',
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
