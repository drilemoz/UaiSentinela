import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.388', build: 388);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.388', build: 388),
      changes: <String>[
        'Corrigida a interrupção do build 2 quando o novo repositório não possui Secrets de assinatura.',
        'Sem credenciais, o CI gera APKs de teste com chave temporária, disponíveis apenas nos artefatos do Actions.',
        'Releases e atualizações oficiais continuam exigindo a mesma chave permanente de assinatura.',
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
