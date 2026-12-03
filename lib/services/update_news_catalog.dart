import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.399', build: 399);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.399', build: 399),
      changes: <String>[
        'Corrigidos os sete apontamentos do Flutter Analyze do APK 8 no módulo Meu celular, mantendo o analisador rigoroso.',
        'Painéis de telemetria do mapa e componentes de monitoramento separados por responsabilidade, preservando o comportamento.',
        'Histórico e documentação atualizados; nenhuma nova funcionalidade ou integração online.',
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
