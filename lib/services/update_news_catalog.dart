import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.492', build: 492);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.492', build: 492),
      changes: <String>[
        'Espaçamentos horizontal e vertical da HOME independentes, incluindo zero real e modo automático.',
        'Distribuição padrão, compacta ou ajustada à altura disponível, sem reduzir ícones ou fontes.',
        'Migração das preferências antigas e backup dos novos ajustes, preservando os atalhos.',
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
