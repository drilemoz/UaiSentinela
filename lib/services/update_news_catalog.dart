import '../models/update_release.dart';

class UpdateNewsCatalog {
  const UpdateNewsCatalog(this.releases);

  final List<UpdateRelease> releases;

  /// Apenas a versão instalada aparece no pop-up Novidades.
  static const currentVersion =
      AppBuildVersion(version: '1.0.510', build: 510);

  static const current = UpdateNewsCatalog(<UpdateRelease>[
    UpdateRelease(
      version: AppBuildVersion(version: '1.0.510', build: 510),
      changes: <String>[
        'Correção do teste preventivo de navegação do build 63, preservando os dois observadores.',
        'Widget opcional Mapas e localização abre o mapa compartilhado sem iniciar GPS na HOME.',
        'Bússola indisponível: orientação de reserva e suspensão de novas tentativas na sessão; HTTP 503: intervalo automático de dez minutos.',
        'Liberação do cache de pesquisa da gaveta sob pressão de memória em segundo plano.',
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
