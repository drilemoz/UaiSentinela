import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.446', build: 446);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.446', build: 446),
      changes: <String>[
        'Diagnóstico geral acessível pela HOME, com estado do launcher no relatório compartilhado.',
        'Registros de falhas e ações separados por sessão para proteger evidências durante a recuperação.',
        'Ciclo de vida registra raiz da tarefa, recriação e finalização sem identificar aplicativos externos.',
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
