import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.397', build: 397);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.397', build: 397),
      changes: <String>[
        'Histórico remoto opcional de até 500 leituras de bateria, apelidos locais e alertas visuais com limites configuráveis.',
        'Exportação de arquivos CSV e JSON de energia pelo seletor de compartilhamento Android; nenhum código de sessão ou GPS exportado.',
        'Reconexão limitada à sessão autorizada e à tela ativa, permissão de rede local também na consulta; sincronização online adiada até AL Sistemas.',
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
