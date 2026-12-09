import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.581', build: 581);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.581', build: 581),
      changes: <String>[
        'Central de atualizações com versão instalada e disponível, progresso, histórico de releases reais e acesso à descrição oficial.',
        'Download automático opcional, desligado por padrão, com agendamento persistente do Android, rede e espaço verificados e instalação manual.',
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
