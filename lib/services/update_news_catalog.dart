import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.461', build: 461);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.461', build: 461),
      changes: <String>[
        'Corrigida a verificação preventiva de identidade do build 37.',
        'Preservado o identificador do protocolo AL Sistemas sem alterar o pacote Android.',
        'Proteção contra nomes antigos mantida com exceções exatas e testes de regressão.',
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
