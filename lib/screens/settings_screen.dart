import '../app/launcher_module_routes.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../app/shared_module_screens.dart';
import '../core/app_metadata.dart';
import '../widgets/uaisentinela_settings_ui.dart';
import '../services/export_preferences_service.dart';
import 'access_guide_screen.dart';
import 'api_services_setup_screen.dart';
import 'advanced_settings_screen.dart';
import 'audio_settings_screen.dart';
import 'alerts_clips_screen.dart';
import 'app_info_screen.dart';
import 'bike_mode_screen.dart';
import 'native_transmitter_screen.dart';
import 'launch_mode_screen.dart';
import 'presets_screen.dart';
import 'statistics_screen.dart';

class SettingsScreen extends StatelessWidget {
  const SettingsScreen({super.key});

  void _push(BuildContext context, Widget screen) {
    Navigator.of(context).push(sharedScreenRoute(screen));
  }

  void _openInfo(BuildContext context, AppInfoSection section) {
    _push(context, AppInfoScreen(initialSection: section));
  }

  Future<void> _configureExportDestination(BuildContext context) async {
    final service = ExportPreferencesService.instance;
    final current = await service.initialize();
    if (!context.mounted) return;
    final selected = await showDialog<ExportDestinationPreference>(
      context: context,
      builder: (dialogContext) => SimpleDialog(
        title: const Text('Local padrão de exportação'),
        children: ExportDestinationPreference.values
            .map(
              (value) => ListTile(
                leading: Icon(
                  value == current
                      ? Icons.radio_button_checked_rounded
                      : Icons.radio_button_off_rounded,
                ),
                title: Text(value.label),
                subtitle: Text(
                  value == ExportDestinationPreference.downloads
                      ? 'Salva automaticamente em Downloads/UaiSentinela.'
                      : 'Abre o seletor do Android em cada exportação.',
                ),
                onTap: () => Navigator.pop(dialogContext, value),
              ),
            )
            .toList(growable: false),
      ),
    );
    if (selected == null) return;
    await service.setDestination(selected);
    if (!context.mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text('Exportações: ${selected.label}.')),
    );
  }

  Future<void> _openLauncher(BuildContext context, {bool settings = false}) async {
    try {
      await const MethodChannel('uaisentinela/launcher').invokeMethod<bool>(settings ? 'openLauncherSettings' : 'openPreview');
    } on PlatformException {
      if (!context.mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Não foi possível abrir o launcher.')),
      );
    } on MissingPluginException {
      if (!context.mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Launcher disponível somente no Android.')),
      );
    }
  }

  Future<void> _openAlSystems(BuildContext context) async {
    try {
      await const MethodChannel('uaisentinela/launcher').invokeMethod<bool>('openAlSystems');
    } on PlatformException {
      if (!context.mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Não foi possível abrir AL Sistemas.')),
      );
    } on MissingPluginException {
      if (!context.mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('AL Sistemas disponível somente no Android.')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final left = <Widget>[
      UaiSentinelaSettingsSection(
        icon: Icons.home_outlined,
        title: 'Launcher e tela inicial',
        subtitle: 'Grade, ícones, gestos, dock e widgets.',
        children: [
          UaiSentinelaSettingsTile(
            icon: Icons.settings_outlined,
            title: 'Configurações do launcher',
            subtitle: 'Abre os ajustes nativos já existentes.',
            onTap: () => _openLauncher(context, settings: true),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.home_outlined,
            title: 'Abrir tela inicial',
            subtitle: 'Experimente o launcher e escolha se deseja torná-lo padrão.',
            onTap: () => _openLauncher(context),
          ),
        ],
      ),
      UaiSentinelaSettingsSection(
        icon: Icons.tune_rounded,
        title: 'Preferências',
        subtitle: 'Áudio, aparência e opções gerais do aplicativo.',
        children: [
          UaiSentinelaSettingsTile(
            icon: Icons.cloud_outlined,
            title: 'AL Sistemas',
            subtitle: 'Identificação local, endereço do servidor e estado da integração.',
            onTap: () => _openAlSystems(context),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.key_rounded,
            title: 'Serviços e APIs',
            subtitle: 'Gerencie as seis integrações, suas chaves e orientações em um só lugar.',
            onTap: () => _push(context, const ApiServicesSetupScreen()),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.library_music_outlined,
            title: 'Áudios e voz',
            subtitle: 'Ouça, troque, grave ou restaure os áudios do Uai Sentinela.',
            onTap: () => _push(context, const AudioSettingsScreen()),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.color_lens_outlined,
            title: 'Tema e cores',
            subtitle: 'Sistema, Claro ou Escuro; Turquesa, Azul, Roxo ou Laranja.',
            onTap: () => _push(context, sharedModuleScreen(SharedModule.appearance)),
          ),
        ],
      ),
      UaiSentinelaSettingsSection(
        icon: Icons.radar_rounded,
        title: 'Monitoramento',
        subtitle: 'Modo, fontes e perfis de monitoramento.',
        children: [
          UaiSentinelaSettingsTile(
            icon: Icons.auto_awesome_motion_outlined,
            title: 'Presets',
            subtitle: 'Casa, Ausente, Noite e Personalizado.',
            onTap: () => _push(context, const PresetsScreen()),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.video_camera_front_outlined,
            title: 'Modo Câmera',
            subtitle: 'Use este celular como câmera na rede local.',
            onTap: () => _push(context, const NativeTransmitterScreen()),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.dashboard_customize_outlined,
            title: 'Alterar modo agora',
            subtitle: 'Escolha Ao vivo, Remoto ou Transmissão sem apagar dados.',
            onTap: () => _push(
              context,
              const LaunchModeScreen(manualReview: true),
            ),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.directions_bike_outlined,
            title: 'Bike e economia',
            subtitle: 'Energia, qualidade da transmissão, telemetria e alertas para uso na bike.',
            onTap: () => _push(context, const BikeModeScreen()),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.video_settings_outlined,
            title: 'Multicâmera',
            subtitle: 'Cadastre câmera local, RTSP e celulares remotos.',
            onTap: () => _push(context, sharedModuleScreen(SharedModule.cameras)),
          ),
        ],
      ),
      UaiSentinelaSettingsSection(
        icon: Icons.notifications_active_outlined,
        title: 'Alertas',
        subtitle: 'Voz, notificações, clipes e mensagens.',
        children: [
          UaiSentinelaSettingsTile(
            icon: Icons.notifications_active_outlined,
            title: 'Alertas e clipes',
            subtitle: 'Configure voz, som, vibração, notificações e gravações locais.',
            onTap: () => _push(context, const AlertsClipsScreen()),
          ),
        ],
      ),
    ];

    final right = <Widget>[
      UaiSentinelaSettingsSection(
        icon: Icons.storage_outlined,
        title: 'Armazenamento',
        subtitle: 'Histórico, espaço, limpeza, backup e estatísticas.',
        children: [
          UaiSentinelaSettingsTile(
            icon: Icons.storage_outlined,
            title: 'Armazenamento e backup',
            subtitle: 'Retenção, limite, limpeza, backup e exportação.',
            onTap: () => _push(context, sharedModuleScreen(SharedModule.backup)),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.download_outlined,
            title: 'Local padrão de exportação',
            subtitle: 'Downloads por padrão ou perguntar onde salvar.',
            onTap: () => _configureExportDestination(context),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.query_stats_outlined,
            title: 'Estatísticas',
            subtitle: 'Resumo por período, câmera, área e horário.',
            onTap: () => _push(context, const StatisticsScreen()),
          ),
        ],
      ),
      UaiSentinelaSettingsSection(
        icon: Icons.settings_suggest_outlined,
        title: 'Sistema',
        subtitle: 'Saúde, permissões e estado do aparelho.',
        children: [
          UaiSentinelaSettingsTile(
            icon: Icons.admin_panel_settings_outlined,
            title: 'Permissões do aplicativo',
            subtitle: 'Revise câmera, notificações e rede local sem repetir o onboarding.',
            onTap: () => _push(
              context,
              const AccessGuideScreen(manualReview: true),
            ),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.monitor_heart_outlined,
            title: 'Saúde do sistema',
            subtitle: 'Câmera, IA, FPS, bateria, temperatura, memória e segundo plano.',
            onTap: () => _push(context, sharedModuleScreen(SharedModule.health)),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.memory_outlined,
            title: 'Ajustes avançados da IA',
            subtitle: 'Confiança, intervalo da IA, repetição e outros parâmetros técnicos.',
            onTap: () => _push(context, const AdvancedSettingsScreen()),
          ),
        ],
      ),
      UaiSentinelaSettingsSection(
        icon: Icons.health_and_safety_outlined,
        title: 'Diagnóstico',
        subtitle: 'Erros, avisos, conexão e ocorrências técnicas.',
        children: [
          UaiSentinelaSettingsTile(
            icon: Icons.bug_report_outlined,
            title: 'Abrir Diagnóstico',
            subtitle: 'Falhas e registros técnicos ficam separados do Histórico.',
            onTap: () => _push(context, sharedModuleScreen(SharedModule.diagnostics)),
          ),
        ],
      ),
      UaiSentinelaSettingsSection(
        icon: Icons.info_outline_rounded,
        title: 'Sobre',
        subtitle: '${AppMetadata.name} · ${AppMetadata.version}+${AppMetadata.build}',
        children: [
          UaiSentinelaSettingsTile(
            icon: Icons.info_outline_rounded,
            title: 'Sobre o aplicativo',
            subtitle: 'Versão, desenvolvedor e informações do projeto.',
            onTap: () => _openInfo(context, AppInfoSection.about),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.history_rounded,
            title: 'Mudanças',
            subtitle: 'Novidades e alterações das versões recentes.',
            onTap: () => _openInfo(context, AppInfoSection.changes),
          ),
          UaiSentinelaSettingsTile(
            icon: Icons.volunteer_activism_outlined,
            title: 'Doações',
            subtitle: 'PIX: ${AppMetadata.pixKey}',
            onTap: () => _openInfo(context, AppInfoSection.donations),
          ),
        ],
      ),
    ];

    return Scaffold(
      appBar: AppBar(
        title: const Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Configurações', style: TextStyle(fontWeight: FontWeight.w800)),
            Text('Tudo organizado em um só lugar', style: TextStyle(fontSize: 12)),
          ],
        ),
      ),
      body: SafeArea(
        child: LayoutBuilder(
          builder: (context, constraints) {
            if (constraints.maxWidth >= 840) {
              return Center(
                child: ConstrainedBox(
                  constraints: const BoxConstraints(maxWidth: 1180),
                  child: Row(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      Expanded(
                        child: ListView(
                          padding: const EdgeInsets.fromLTRB(18, 12, 9, 28),
                          children: left,
                        ),
                      ),
                      Expanded(
                        child: ListView(
                          padding: const EdgeInsets.fromLTRB(9, 12, 18, 28),
                          children: right,
                        ),
                      ),
                    ],
                  ),
                ),
              );
            }
            return Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 760),
                child: ListView(
                  padding: const EdgeInsets.fromLTRB(16, 10, 16, 28),
                  children: [...left, ...right],
                ),
              ),
            );
          },
        ),
      ),
    );
  }

}

