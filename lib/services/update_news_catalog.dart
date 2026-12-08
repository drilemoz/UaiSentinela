import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.502', build: 502);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.502', build: 502),
      changes: <String>[
        'Corrige a análise estática do atualizador, com bloco explícito na condição de início do download.',
        'Mantém o download em segundo plano e as verificações de integridade e assinatura da versão anterior.',
        'Sincroniza o versionamento, documentação e histórico de mudanças sem alterar as funções do launcher.',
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
