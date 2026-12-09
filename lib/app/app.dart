import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import 'launcher_module_routes.dart';
import 'launcher_module_navigation.dart';

import '../core/uaisentinela_design.dart';
import '../screens/access_guide_screen.dart';
import '../screens/api_services_setup_screen.dart';
import '../screens/native_transmitter_screen.dart';
import '../screens/home_screen.dart';
import '../screens/map_workspace_shell.dart';
import '../services/background_monitor_service.dart';
import '../screens/launch_mode_screen.dart';
import '../screens/monitor_connect_screen.dart';
import '../services/appearance_settings_service.dart';
import '../services/bike_pressure_safety_service.dart';
import '../services/app_launch_mode_service.dart';
import '../services/esp32_telemetry_service.dart';
import '../services/global_audio_service.dart';
import '../services/data_usage_service.dart';
import '../services/native_platform_service.dart';
import '../services/startup_guard.dart';
import '../services/transmitter_exclusive_policy.dart';
import '../widgets/update_news_host.dart';
import '../widgets/diagnostic_recovery_host.dart';
import '../services/error_log_service.dart';
import '../services/automatic_diagnostics_service.dart';
import '../services/diagnostic_route_observer.dart';
import '../widgets/diagnostic_ui_interaction_capture.dart';
import '../services/github_release_update_service.dart';
import 'shared_module_screens.dart';

class UaiSentinelaApp extends StatefulWidget {
  const UaiSentinelaApp({super.key});

  @override
  State<UaiSentinelaApp> createState() => _UaiSentinelaAppState();
}

class _UaiSentinelaAppState extends State<UaiSentinelaApp> with WidgetsBindingObserver {
  final _navigatorKey = GlobalKey<NavigatorState>();
  bool _checkingForeground = false;
  static const _moduleChannel = MethodChannel('uaisentinela/launcher_modules');
  bool _moduleReady = false;
  bool _checkingModule = false;
  bool _moduleCheckAgain = false;
  final _moduleNavigation = LauncherModuleNavigation();
  String? _handledModuleToken;
  String? _handledModuleOutcome;

  void _enableModuleRequests() {
    _moduleReady = true;
    unawaited(_checkModuleRequest());
  }

  Future<void> _checkModuleRequest() async {
    if (!mounted || !_moduleReady ||
        WidgetsBinding.instance.lifecycleState != AppLifecycleState.resumed) {
      return;
    }
    if (_checkingModule) {
      _moduleCheckAgain = true;
      return;
    }
    _checkingModule = true;
    try {
      // Finish asynchronous startup checks before inspecting the mailbox.
      final completed = await NativePlatformService.instance.onboardingCompleted();
      if (!mounted || WidgetsBinding.instance.lifecycleState != AppLifecycleState.resumed) {
        return;
      }
      final request = await _moduleChannel.invokeMapMethod<String, String>('peek');
      if (!mounted || WidgetsBinding.instance.lifecycleState != AppLifecycleState.resumed) {
        return;
      }
      final id = request?['id'];
      final token = request?['token'];
      final navigator = _navigatorKey.currentState;
      if (id == null || token == null || navigator == null) {
        return;
      }
      if (_handledModuleToken == token && _handledModuleOutcome != null) {
        await _acknowledgeModule(token, _handledModuleOutcome!);
        return;
      }
      final current = await _moduleChannel.invokeMethod<bool>(
        'isCurrent', <String, String>{'token': token},
      );
      if (!mounted || !navigator.mounted || current != true ||
          WidgetsBinding.instance.lifecycleState != AppLifecycleState.resumed) {
        return;
      }
      final screen = launcherModuleScreen(id);
      // Do not bypass role selection, monitor mode or transmitter isolation.
      if (!completed || screen == null ||
          AppLaunchModeService.instance.mode != AppLaunchMode.normal ||
          TransmitterExclusivePolicy.enabled) {
        if (completed && screen != null) {
          ScaffoldMessenger.maybeOf(navigator.context)?.showSnackBar(
            const SnackBar(content: Text('Atalhos dos módulos disponíveis no modo normal.')),
          );
        }
        await _acknowledgeModule(token, screen == null ? 'invalid' : 'blocked');
        return;
      }
      final name = launcherModuleRouteName(id);
      final presence = _moduleNavigation.presence(name);
      if (presence != ModuleRoutePresence.absent) {
        if (presence == ModuleRoutePresence.covered) {
          ScaffoldMessenger.maybeOf(navigator.context)?.showSnackBar(
            const SnackBar(content: Text('Módulo já aberto. Use Voltar para retornar sem perder alterações.')),
          );
        }
        await _acknowledgeModule(token, presence == ModuleRoutePresence.current ? 'current' : 'covered');
        return;
      }
      final route = sharedScreenRoute(screen);
      // Keep the existing stack, including any unsaved editor state.
      unawaited(navigator.push<void>(route));
      // A newer shortcut must survive acknowledgement of this one.
      // The observer must have accepted the route, not just the platform intent.
      if (_moduleNavigation.presence(name) != ModuleRoutePresence.absent) {
        await _acknowledgeModule(token, 'pushed');
      }
    } on MissingPluginException {
      // Non-Android platforms and tests have no launcher bridge.
    } on PlatformException {
      // A failed bridge must not block normal startup.
    } finally {
      _checkingModule = false;
      if (_moduleCheckAgain) {
        _moduleCheckAgain = false;
        unawaited(_checkModuleRequest());
      }
    }
  }

  Future<void> _acknowledgeModule(String token, String outcome) async {
    // Retain the receipt locally if a channel failure follows a successful push.
    _handledModuleToken = token;
    _handledModuleOutcome = outcome;
    await _moduleChannel.invokeMethod<bool>('acknowledge', <String, String>{'token': token, 'outcome': outcome});
  }

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _moduleChannel.setMethodCallHandler((call) async {
      if (call.method == 'available') unawaited(_checkModuleRequest());
    });
    WidgetsBinding.instance.addPostFrameCallback((_) => _checkForeground());
  }

  @override
  void dispose() {
    _moduleChannel.setMethodCallHandler(null);
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      _checkForeground();
      unawaited(_checkModuleRequest());
    }
  }

  void _checkForeground() {
    if (!mounted || _checkingForeground) return;
    _checkingForeground = true;
    unawaited(_checkUpdates());
  }

  Future<void> _checkUpdates() async {
    try {
      final service = UaiSentinelaGitHubUpdateService.instance;
      final release = await service.checkOnForeground();
      if (!mounted || release == null) return;
      final navigator = _navigatorKey.currentState;
      final context = navigator?.context;
      if (context == null || !context.mounted) return;
      final open = await showDialog<bool>(
        context: context,
        builder: (dialogContext) => AlertDialog(
          scrollable: true,
          title: Text(service.readyToInstall
              ? 'Atualização pronta: ${release.version}+${release.build}'
              : 'Atualização disponível: ${release.version}+${release.build}'),
          content: Text(service.readyToInstall
              ? 'O APK foi validado. Abra a central de atualizações para confirmar a instalação.'
              : 'Há uma nova versão do Uai Sentinela no GitHub. O download automático depende da sua preferência; a instalação exige sua autorização.'),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(dialogContext, false),
              child: const Text('Agora não'),
            ),
            FilledButton(
              onPressed: () => Navigator.pop(dialogContext, true),
              child: const Text('Ver atualização'),
            ),
          ],
        ),
      );
      service.dismiss(release);
      if (open == true && mounted) {
        _navigatorKey.currentState?.push(
          sharedScreenRoute(sharedModuleScreen(SharedModule.updates)),
        );
      }
    } catch (_) {
      // Sem internet ou GitHub indisponível: nunca bloquear a inicialização.
    } finally {
      _checkingForeground = false;
    }
  }

  ThemeData _theme({required Brightness brightness, required Color seed}) =>
      UaiSentinelaTheme.build(brightness: brightness, seed: seed);

  @override
  Widget build(BuildContext context) {
    final appearance = AppearanceSettingsService.instance;
    return AnimatedBuilder(
      animation: appearance,
      builder: (context, _) => MaterialApp(
        debugShowCheckedModeBanner: false,
        title: 'Uai Sentinela',
        navigatorKey: _navigatorKey,
        navigatorObservers: [DiagnosticRouteObserver.instance, _moduleNavigation],
        builder: (context, child) => DiagnosticUiInteractionCapture(
          child: child ?? const SizedBox.shrink(),
        ),
        themeMode: appearance.themeMode,
        theme: _theme(brightness: Brightness.light, seed: appearance.seedColor),
        darkTheme: _theme(brightness: Brightness.dark, seed: appearance.seedColor),
        home: DiagnosticRecoveryHost(child: _StartupGate(onReady: _enableModuleRequests)),
      ),
    );
  }
}


class _StartupGate extends StatefulWidget {
  const _StartupGate({required this.onReady});

  final VoidCallback onReady;

  @override
  State<_StartupGate> createState() => _StartupGateState();
}

class _StartupGateState extends State<_StartupGate> {
  static const Duration _requiredStartupTimeout = Duration(seconds: 4);
  static const Duration _optionalStartupTimeout = Duration(seconds: 8);

  final StartupGuard _startupGuard = const StartupGuard();
  bool? _onboardingCompleted;
  bool _apiSetupPending = false;
  AppLaunchMode? _launchMode;
  bool _launchModeLoaded = false;
  bool _resumeMonitoring = false;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final completed =
        await _startupGuard.run<bool>(
          NativePlatformService.instance.onboardingCompleted,
          timeout: _requiredStartupTimeout,
          onError: (error, stackTrace) => _traceStartupIssue(
            'onboarding',
            error,
            stackTrace,
          ),
        ) ??
        false;
    final apiSetupPending = !completed
        ? (await _startupGuard.run<bool>(
                NativePlatformService.instance.apiSetupPending,
                timeout: _requiredStartupTimeout,
              ) ?? false)
        : false;
    final launchMode = completed
        ? await _startupGuard.run<AppLaunchMode?>(
            AppLaunchModeService.instance.initialize,
            timeout: _requiredStartupTimeout,
            onError: (error, stackTrace) => _traceStartupIssue(
              'modo inicial',
              error,
              stackTrace,
            ),
          )
        : null;

    final resumeMonitoring = completed && launchMode == AppLaunchMode.normal
        ? (await _startupGuard.run<bool>(
                BackgroundMonitorService.consumeResumeRequest,
                timeout: _requiredStartupTimeout,
              ) ?? false)
        : false;

    if (!mounted) return;
    setState(() {
      _resumeMonitoring = resumeMonitoring;
      _onboardingCompleted = completed;
      _apiSetupPending = apiSetupPending;
      _launchMode = launchMode;
      _launchModeLoaded = true;
    });

    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted) widget.onReady();
    });

    final initialSection = switch (launchMode) {
      AppLaunchMode.normal => 'Início',
      AppLaunchMode.monitor => 'Ao vivo',
      AppLaunchMode.bike => 'Mapas',
      AppLaunchMode.transmission => 'Transmissão',
      null => 'Escolha de modo',
    };
    AutomaticDiagnosticsService.instance.setUiSection(initialSection);

    if (completed && launchMode != AppLaunchMode.transmission) {
      WidgetsBinding.instance.addPostFrameCallback((_) {
        if (!mounted) {
          return;
        }
        unawaited(_initializeOptionalServices());
      });
    }
  }

  Future<void> _initializeOptionalServices() async {
    if (TransmitterExclusivePolicy.enabled ||
        _launchMode == AppLaunchMode.transmission) {
      return;
    }
    await Future.wait<void>(<Future<void>>[
      if (_launchMode != AppLaunchMode.normal &&
        _launchMode != AppLaunchMode.bike &&
        _launchMode != AppLaunchMode.transmission) ...[
        _initializeOptionalService(
          'ESP32',
          Esp32TelemetryService.instance.initialize,
        ),
        _initializeOptionalService(
          'segurança Bike',
          BikePressureSafetyService.instance.initialize,
        ),
      ],
      _initializeOptionalService(
        'áudio global',
        GlobalAudioService.instance.initialize,
      ),
      _initializeOptionalService(
        'uso de dados',
        DataUsageService.instance.initialize,
      ),
    ]);
  }

  Future<void> _initializeOptionalService(
    String name,
    Future<void> Function() initialize,
  ) =>
      _startupGuard.runOptional(
        () async {
          if (TransmitterExclusivePolicy.enabled) return;
          await initialize();
        },
        timeout: _optionalStartupTimeout,
        onError: (error, stackTrace) =>
            _traceStartupIssue(name, error, stackTrace),
      );

  void _traceStartupIssue(
    String stage,
    Object error,
    StackTrace stackTrace,
  ) {
    unawaited(ErrorLogService.instance.recordException(source: 'Inicialização',
        error: error, stackTrace: stackTrace, message: 'Falha na etapa $stage'));
    debugPrint('Uai Sentinela startup [$stage]: $error');
    debugPrintStack(stackTrace: stackTrace);
  }

  @override
  Widget build(BuildContext context) {
    final completed = _onboardingCompleted;
    if (completed == null || !_launchModeLoaded) {
      return const Scaffold(
        body: Center(child: CircularProgressIndicator()),
      );
    }
    if (completed) {
      final launchMode = _launchMode;
      final destination = switch (launchMode) {
        AppLaunchMode.normal => _resumeMonitoring
            ? const HomeScreen(resumeMonitorOnLoad: true)
            : const HomeScreen(),
        AppLaunchMode.monitor => const MonitorConnectScreen(),
        AppLaunchMode.bike => const MapWorkspaceShell(),
        AppLaunchMode.transmission => const NativeTransmitterScreen(),
        null => const LaunchModeScreen(),
      };
      return _PermissionReminderHost(
        checkCameraAndNetwork: launchMode == AppLaunchMode.monitor ||
            launchMode == AppLaunchMode.transmission || _resumeMonitoring,
        transmitterExclusive: launchMode == AppLaunchMode.transmission,
        child: destination,
      );
    }
    if (_apiSetupPending) {
      return const UpdateNewsHost(
        child: ApiServicesSetupScreen(initialSetup: true),
      );
    }
    return const UpdateNewsHost(child: AccessGuideScreen());
  }
}

/// Orienta novamente sobre permissões obrigatórias removidas após o onboarding,
/// sem reiniciar a seleção de modo nem apagar a preferência do usuário.
class _PermissionReminderHost extends StatefulWidget {
  const _PermissionReminderHost({
    required this.child,
    required this.checkCameraAndNetwork,
    required this.transmitterExclusive,
  });

  final Widget child;
  final bool checkCameraAndNetwork;
  final bool transmitterExclusive;

  @override
  State<_PermissionReminderHost> createState() => _PermissionReminderHostState();
}

class _PermissionReminderHostState extends State<_PermissionReminderHost> {
  bool _checked = false;

  Future<void> _checkPermissions() async {
    if (_checked || !mounted) return;
    _checked = true;
    if (!widget.checkCameraAndNetwork) return;
    final native = NativePlatformService.instance;
    final results = await Future.wait<Object>([
      native.cameraPermissionStatus(),
      native.localNetworkPermissionStatus(),
    ]);
    if (!mounted) return;
    final camera = results[0] as CameraPermissionStatus;
    final network = results[1] as LocalNetworkPermissionStatus;
    final missing = <String>[
      if (!camera.granted) 'câmera',
      if (network.required && !network.granted) 'rede local/dispositivos próximos',
    ];
    if (missing.isEmpty) return;

    final review = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        scrollable: true,
        title: const Text('Permissão pendente'),
        content: Text(
          'O acesso a ${missing.join(' e ')} está desativado. Algumas funções podem não abrir até você revisar essa permissão.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext, false),
            child: const Text('Agora não'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(dialogContext, true),
            child: const Text('Revisar permissões'),
          ),
        ],
      ),
    );
    if (review != true || !mounted) return;
    await Navigator.of(context).push<void>(
      MaterialPageRoute<void>(
        builder: (_) => const AccessGuideScreen(manualReview: true),
      ),
    );
  }

  @override
  Widget build(BuildContext context) => widget.transmitterExclusive
      ? widget.child
      : UpdateNewsHost(onHandled: _checkPermissions, child: widget.child);
}
