import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.424', build: 424);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.424', build: 424),
      changes: <String>[
        'Papel de parede do Android na área de trabalho, sem copiar imagens para o aplicativo.',
        'Escurecimento configurável, nomes dos aplicativos legíveis e dock translúcido.',
        'Gaveta e painel opcional preservados com fundo opaco; seletor de papel de parede pelo sistema.',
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
