import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.496', build: 496);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.496', build: 496),
      changes: <String>[
        'Personalização individual de ícones na HOME, gaveta, dock e pastas.',
        'Permite importar imagem local, escolher ícone de aplicativo ou pacote instalado e restaurar o original.',
        'Preserva preferências, usa cache limitado e fallback seguro; SDK 36 e integração AL Sistemas mantidos.',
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
