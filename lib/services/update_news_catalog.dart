import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.523', build: 523);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.523', build: 523),
      changes: <String>[
        'Pré-carregamento especulativo de ícones limitado à gaveta aberta e sem pesquisa, com início adiado e lote reduzido.',
        'Cancelamento do pré-carregamento ao sair da gaveta, pausar ou receber alerta de memória; resultados especulativos obsoletos não entram no cache.',
        'Últimos instalados ordenados apenas na atualização do catálogo, mantendo a pesquisa e a posição da gaveta.',
        'Preservação da resolução configurada, dos pacotes de ícones, do relógio e da previsão do tempo.',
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
