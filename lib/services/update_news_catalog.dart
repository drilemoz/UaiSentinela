import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.551', build: 551);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.551', build: 551),
      changes: <String>[
        'Adaptador da grade da HOME e da gaveta separado da atividade principal, preservando a aparência e os gestos existentes.',
        'Atualização dos dados de células e pesquisa centralizada no adaptador, sem modificar as preferências ou adicionar recursos.',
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
