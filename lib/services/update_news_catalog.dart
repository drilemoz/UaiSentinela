import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.593', build: 593);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.593', build: 593),
      changes: <String>[
        'APIs, uso de dados, armazenamento e backups com cabeçalhos comuns, ações agrupadas e confirmação de limpeza manual.',
        'Diagnóstico, histórico, galeria e estatísticas com rolagem e filtros adaptáveis, preservando relatórios e dados.',
        'Corrige o erro de sintaxe do relógio no build 91, sem alterar a lógica de toque prolongado.',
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
