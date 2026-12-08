import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.508', build: 508);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.508', build: 508),
      changes: <String>[
        'Widget opcional Energia e autonomia na HOME, inclusive no modo desktop.',
        'Painel rápido, widget e resumo compartilham uma leitura real e o ciclo de atualização de 15 segundos.',
        'Diagnóstico da origem da corrente e acesso ao painel sem criar outro serviço ou histórico.',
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
