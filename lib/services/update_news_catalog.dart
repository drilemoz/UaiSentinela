import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.599', build: 599);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.599', build: 599),
      changes: <String>[
        'Redesenha a Central de Energia com indicador circular, grade 2 × 2, atalhos e painéis próprios.',
        'Laboratório com cartões de modalidades, Power Bank, durações ampliadas e gráficos de corrente medida.',
        'Histórico local separado, filtros, datas brasileiras e dispositivos com adição por QR ou código em diálogo.',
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
