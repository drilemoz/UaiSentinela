import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.420', build: 420);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.420', build: 420),
      changes: <String>[
        'Correção da verificação preventiva da build 19 para a inicialização atual.',
        'Preservação da ordem de novidades e lembrete de permissões e do modo exclusivo.',
        'Testes antecipados do contrato de inicialização, incluindo mutações de regressão.',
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
