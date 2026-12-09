import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.549', build: 549);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.549', build: 549),
      changes: <String>[
        'Criação de pasta na grade da HOME ao arrastar um atalho sobre outro e aguardar a sobreposição; o destino mantém a célula e os demais atalhos são preservados.',
        'Adição de atalhos a pastas da grade, miniaturas com ícones, armazenamento conjunto de membros e posição e diagnóstico de agrupamento.',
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
