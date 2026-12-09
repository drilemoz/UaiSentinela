import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.557', build: 557);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.557', build: 557),
      changes: <String>[
        'Dock com renderização separada e limpeza de caches centralizada, preservando os gestos existentes.',
        'Configurações com Voltar legível, lupa, ajuda e X no cabeçalho; recuperação limitada de carregamentos de ícones descartados ou malsucedidos.',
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
