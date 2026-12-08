import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.519', build: 519);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.519', build: 519),
      changes: <String>[
        'Acesso direto entre os ajustes nativos do launcher e as configurações gerais do Sentinela.',
        'Ações de APIs e ajuda compactas, com quebra responsiva e áreas de toque de 48 dp.',
        'Relógio com datas em português do Brasil e previsão horária sem corte lateral.',
        'Preferências e serviços existentes preservados; nenhuma nova permissão.',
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
