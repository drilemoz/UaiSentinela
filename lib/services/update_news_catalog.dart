import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.598', build: 598);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.598', build: 598),
      changes: <String>[
        'Corrige a perda do aplicativo selecionado durante toques curtos e prolongados na tela inicial e na gaveta.',
        'Preserva a identidade e a célula selecionadas no início do toque; não abre outro aplicativo se o vínculo mudar.',
        'Diagnóstico registra recuperação do alvo e motivos de rejeição sem nomes de aplicativos ou coordenadas.',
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
