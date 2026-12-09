import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.544', build: 544);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.544', build: 544),
      changes: <String>[
        'Pastas com controlador independente, validação dos atalhos e remoção direta pelo menu contextual.',
        'Gestos da HOME e dock toleram pequenos movimentos; diagnóstico distingue motivos de rejeição. Cache de pesquisa liberado em segundo plano e seletores com orçamento de ícones limitado.',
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
