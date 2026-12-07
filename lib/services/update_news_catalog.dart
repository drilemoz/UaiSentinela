import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.464', build: 464);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.464', build: 464),
      changes: <String>[
        'Sincronização periódica autorizada dos indicadores técnicos enquanto o launcher está visível.',
        'Sete intervalos configuráveis, com seleção de categorias e botão para desativar.',
        'Envio suspenso sem internet validada; localização e aplicativos continuam manuais.',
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
