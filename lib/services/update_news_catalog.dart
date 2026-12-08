import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.514', build: 514);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.514', build: 514),
      changes: <String>[
        'Toque no relógio abre a central de horário, previsão, bateria e AL Sistemas; edição permanece nas configurações da HOME.',
        'Previsão reutiliza Mapas, bateria reutiliza Meu celular e AL Sistemas exibe vínculo local e último envio confirmado sem enviar dados.',
        'Pressão longa reconhecida abre o menu após breve janela de arraste, ou ao soltar; o arraste usa movimento a partir da pressão reconhecida.',
        'Toques em aplicativos diferentes não são bloqueados pelo antiduplo clique; abertura pela HOME não reconstrói a gaveta desnecessariamente.',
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
