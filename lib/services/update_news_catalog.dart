import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.591', build: 591);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.591', build: 591),
      changes: <String>[
        'Toque prolongado da HOME e gaveta usa a posição reconhecida pelo GridView, com validação de identidade e posição do aplicativo.',
        'Rejeita células vazias, pastas e vínculos reciclados sem escolher outro aplicativo; diagnóstico distingue menu direto, alvo perdido e vínculo inválido.',
        'Correção prioritária de interação; a fila visual permanece em 60%.',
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
