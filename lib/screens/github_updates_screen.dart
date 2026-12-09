import 'dart:async';

import 'package:flutter/material.dart';

import '../core/app_metadata.dart';
import '../services/github_release_update_service.dart';

/// Tela acessível em Sobre. Atualizações são verificadas online, mas o app
/// continua funcional offline. Instalação exige ação explícita.
class GitHubUpdatesScreen extends StatefulWidget {
  const GitHubUpdatesScreen({super.key});

  @override
  State<GitHubUpdatesScreen> createState() => _GitHubUpdatesScreenState();
}

class _GitHubUpdatesScreenState extends State<GitHubUpdatesScreen> with WidgetsBindingObserver {
  final _updates = UaiSentinelaGitHubUpdateService.instance;
  String? _installMessage;
  Timer? _poll;
  int _idleTicks = 0;

  void _startPolling() {
    _poll?.cancel();
    _poll = Timer.periodic(const Duration(seconds: 1), (_) {
      _idleTicks++;
      if (_updates.downloading || (_updates.autoDownload && _idleTicks % 15 == 0)) {
        unawaited(_updates.refreshDownload());
      }
    });
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      unawaited(_updates.refreshDownload());
      _startPolling();
    } else {
      _poll?.cancel();
    }
  }

  @override
  void dispose() {
    _poll?.cancel();
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _startPolling();
    unawaited(_restore());
  }

  Future<void> _restore() async {
    await _updates.loadPreferences();
    await _updates.refreshDownload();
    if (_updates.status == UaiSentinelaUpdateStatus.idle) {
      await _updates.check(force: false);
    } else {
      await _updates.loadHistory();
    }
  }

  static String _size(int bytes) => '${(bytes / 1048576).toStringAsFixed(1)} MiB';

  Future<void> _confirmDownload(UaiSentinelaGitHubRelease release) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text('Baixar ${release.version}+${release.build}?'),
        content: Text(
          'O APK ${release.architectureLabel} (${_size(release.size)}) será baixado do GitHub em segundo plano e conferido por SHA-256. '
          '${_updates.wifiOnly ? 'Somente Wi-Fi não tarifado. ' : 'Wi-Fi ou dados móveis, sem roaming. '}'
          'A instalação só ocorrerá com sua autorização no Android. '
          'Não desinstale a versão atual, pois isso pode apagar seus dados.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext, false),
            child: const Text('Cancelar'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(dialogContext, true),
            child: const Text('Baixar'),
          ),
        ],
      ),
    );
    if (confirmed == true) await _updates.download(release);
  }

  Future<void> _install() async {
    final response = await _updates.install();
    if (mounted) setState(() => _installMessage = response);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Atualizações'), actions: [IconButton(tooltip: 'Verificar atualizações', onPressed: () => unawaited(_updates.check()), icon: const Icon(Icons.refresh))]),
      body: SafeArea(
        child: AnimatedBuilder(
          animation: _updates,
          builder: (context, _) {
            final release = _updates.latest;
            final checking = _updates.status == UaiSentinelaUpdateStatus.checking;
            return ListView(
              padding: const EdgeInsets.fromLTRB(18, 16, 18, 28),
              children: [
                Card(child: Column(children: [
                  const ListTile(leading: Icon(Icons.verified_outlined), title: Text('Instalada'), subtitle: Text('${AppMetadata.version}+${AppMetadata.build}')),
                  if (release != null && _updates.status != UaiSentinelaUpdateStatus.error) ListTile(leading: const Icon(Icons.system_update_alt), title: const Text('Disponível'), subtitle: Text('${release.version}+${release.build} · ${release.size > 0 ? _size(release.size) : 'APK indisponível'}')),
                  ListTile(leading: const Icon(Icons.info_outline), title: const Text('Estado'), subtitle: Text(_updates.readyToInstall ? 'APK verificado' : _updates.downloading ? 'Download em andamento' : switch (_updates.status) {
                    UaiSentinelaUpdateStatus.idle => 'Ainda não consultado',
                    UaiSentinelaUpdateStatus.checking => 'Consultando',
                    UaiSentinelaUpdateStatus.upToDate => 'Atualizado',
                    UaiSentinelaUpdateStatus.available => 'Atualização encontrada',
                    UaiSentinelaUpdateStatus.error => 'Falha na consulta',
                  })),
                ])),
                const SizedBox(height: 8),
                FilledButton.icon(
                  onPressed: checking || _updates.downloading || _updates.readyToInstall || _updates.changingDownload
                      ? null
                      : () => unawaited(_updates.check()),
                  icon: const Icon(Icons.system_update_outlined),
                  label: const Text('Verificar atualizações'),
                ),
                Card(child: Column(children: [
                  SwitchListTile(
                    title: const Text('Download automático'),
                    subtitle: const Text('Verifica em segundo plano, sem instalar. O Android define o horário. Cancelar um download impede a repetição automática do mesmo build.'),
                    value: _updates.autoDownload,
                    onChanged: !_updates.preferencesLoaded || _updates.changingDownload ? null : (value) => unawaited(_updates.setAutomatic(value)),
                  ),
                SwitchListTile(
                  contentPadding: EdgeInsets.zero,
                  title: const Text('Baixar somente por Wi-Fi'),
                  subtitle: const Text('Desative para permitir dados móveis. Roaming bloqueado.'),
                  value: _updates.wifiOnly,
                  onChanged: !_updates.preferencesLoaded || _updates.downloading || _updates.readyToInstall || _updates.changingDownload
                      ? null : _updates.setWifiOnly,
                ),
                ])),
                const SizedBox(height: 16),
                if (checking) ...[
                  const LinearProgressIndicator(),
                  const SizedBox(height: 10),
                  const Text('Consultando GitHub Releases…'),
                ] else if (_updates.status == UaiSentinelaUpdateStatus.upToDate) ...[
                  const ListTile(
                    leading: Icon(Icons.check_circle_outline),
                    title: Text('O Uai Sentinela está atualizado'),
                  ),
                ] else if (_updates.status == UaiSentinelaUpdateStatus.error) ...[
                  Text(
                    _updates.message ?? 'Não foi possível consultar o GitHub.',
                    style: TextStyle(color: Theme.of(context).colorScheme.error),
                  ),
                  const SizedBox(height: 10),
                  const Text('Sem internet, o Uai Sentinela continua funcionando normalmente.'),
                ] else if (_updates.status == UaiSentinelaUpdateStatus.available && release != null) ...[
                  Card(
                    child: Padding(
                      padding: const EdgeInsets.all(16),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text('Versão disponível: ${release.version}+${release.build}',
                              style: Theme.of(context).textTheme.titleMedium),
                          const SizedBox(height: 6),
                          if (release.size > 0)
                            Text('APK ${release.architectureLabel} · ${_size(release.size)}'),
                          if (release.notes.trim().isNotEmpty) ...[
                            const SizedBox(height: 12),
                            Text('Novidades', style: Theme.of(context).textTheme.titleSmall),
                            const SizedBox(height: 6),
                            SelectableText(release.notesDisplay),
                          ] else const Text('Release sem descrição publicada.'),
                        ],
                      ),
                    ),
                  ),
                  const SizedBox(height: 12),
                  if (release.downloadUrl == null)
                    const Text('Uma versão nova foi publicada, mas nenhum APK '
                        'compatível com a verificação interna foi encontrado. '
                        'Abra Releases no GitHub para consultar os arquivos oficiais.')
                  else if (release.sha256Digest == null)
                    const Text('A Release não informa um SHA-256 verificável. '
                        'O download interno está bloqueado; consulte a página oficial.')
                  else if (!_updates.downloading && !_updates.readyToInstall)
                    FilledButton.icon(
                      onPressed: _updates.changingDownload ? null : () => unawaited(_confirmDownload(release)),
                      icon: const Icon(Icons.download_outlined),
                      label: Text(_updates.downloadState == 'failed' ? 'Tentar novamente' : 'Baixar atualização'),
                    ),
                ],
                if (_updates.downloading) ...[
                  const SizedBox(height: 14),
                  Text(switch (_updates.downloadState) {
                    'queued' => 'Download na fila',
                    'paused' => 'Download aguardando rede ou nova tentativa',
                    _ => 'Baixando em segundo plano',
                  }),
                  if (_updates.downloadMessage != null) Text(_updates.downloadMessage!),
                  Text('Progresso ${_updates.totalBytes > 0 ? '${(_updates.downloadedBytes / _updates.totalBytes * 100).clamp(0, 100).toStringAsFixed(0)}%' : ''}'),
                  const SizedBox(height: 6),
                  LinearProgressIndicator(
                    value: _updates.totalBytes > 0
                        ? (_updates.downloadedBytes / _updates.totalBytes).clamp(0.0, 1.0)
                        : null,
                  ),
                  const SizedBox(height: 8),
                  const Text('Pode voltar à HOME ou abrir outros aplicativos. O Android gerencia o download.'),
                  Text('${_size(_updates.downloadedBytes)} de ${_size(_updates.totalBytes)} · '
                      '${_size(_updates.speedBytesPerSecond.round())}/s'),
                  if (_updates.speedBytesPerSecond > 0 &&
                      _updates.totalBytes > _updates.downloadedBytes)
                    Text('Tempo restante aproximado: '
                        '${((_updates.totalBytes - _updates.downloadedBytes) / _updates.speedBytesPerSecond / 60).ceil()} min'),
                  OutlinedButton.icon(
                    onPressed: _updates.changingDownload ? null : _updates.cancelDownload,
                    icon: const Icon(Icons.cancel_outlined),
                    label: const Text('Cancelar download'),
                  ),
                ],
                if (_updates.downloadError != null) ...[
                  const SizedBox(height: 8),
                  Text(_updates.downloadError!,
                      style: TextStyle(color: Theme.of(context).colorScheme.error)),
                ],
                if (_updates.readyToInstall &&
                    _updates.status == UaiSentinelaUpdateStatus.available) ...[
                  const SizedBox(height: 14),
                  const Text('APK baixado. SHA-256, pacote, versão, ABI e assinatura conferidos.'),
                  FilledButton.icon(
                    onPressed: _updates.changingDownload ? null : () => unawaited(_install()),
                    icon: const Icon(Icons.install_mobile_outlined),
                    label: const Text('Instalar atualização'),
                  ),
                  OutlinedButton.icon(
                    onPressed: _updates.changingDownload ? null : _updates.cancelDownload,
                    icon: const Icon(Icons.delete_outline),
                    label: const Text('Descartar APK baixado'),
                  ),
                ],
                if (_installMessage != null) ...[
                  const SizedBox(height: 8),
                  Text(_installMessage!),
                ],
                const SizedBox(height: 20),
                Text('Histórico de novidades', style: Theme.of(context).textTheme.titleLarge),
                const Text('Releases publicadas consultadas (até 40). Descrições publicadas, com formatação de leitura. Links podem ser copiados; abra a release oficial para consultar o texto completo.'),
                if (_updates.checkedAt != null) Text('Última consulta: ${_updates.checkedAt!.toLocal().toString().split('.').first} (pode usar cache de 1 min)'),
                if (_updates.historyError != null) Text(_updates.historyError!),
                if (_updates.history.isEmpty) const Text('Histórico ainda indisponível.'),
                for (final item in _updates.history)
                  Card(child: ExpansionTile(
                    title: Text('${item.version}+${item.build}'),
                    subtitle: Text(item.notesSummary, maxLines: 3, overflow: TextOverflow.ellipsis),
                    children: [Padding(padding: const EdgeInsets.all(12), child: SelectableText(item.notes.trim().isEmpty ? 'Sem descrição publicada.' : item.notesDisplay)),
                      TextButton(onPressed: () => unawaited(_updates.openRelease(item.tag)), child: const Text('Consultar esta release no GitHub'))],
                  )),
                const SizedBox(height: 12),
                OutlinedButton.icon(
                  onPressed: () => unawaited(_updates.openReleases()),
                  icon: const Icon(Icons.open_in_new),
                  label: const Text('Abrir Releases no GitHub'),
                ),
                const SizedBox(height: 12),
                const Text('A verificação é feita ao abrir e ao retomar o aplicativo, '
                    'com intervalo mínimo de um minuto. O download continua em segundo plano. O download automático é opcional e desativado inicialmente; a instalação é sempre manual. '
                    'A atualização exige a mesma assinatura '
                    'da versão instalada para preservar seus dados.'),
              ],
            );
          },
        ),
      ),
    );
  }
}
