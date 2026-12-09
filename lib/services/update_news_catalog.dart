import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.583', build: 583);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.583', build: 583),
      changes: <String>[
        'Central do relógio com atualização do clima no cabeçalho do cartão, bateria e AL Sistemas acessíveis pelo cartão inteiro e estado local de sincronização.',
        'Central de energia com barra de carga, métricas reais, autonomia, avisos, monitoramento e atalhos de histórico, testes e economia.',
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
