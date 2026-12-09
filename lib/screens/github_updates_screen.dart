import 'dart:async';

import 'package:flutter/material.dart';

import '../core/app_metadata.dart';
import '../core/uaisentinela_design.dart';
import '../widgets/uaisentinela_ui.dart';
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
        scrollable: true,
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

  static String _formatDate(DateTime value) {
    final local = value.toLocal();
    String two(int n) => n.toString().padLeft(2, '0');
    return '${two(local.day)}/${two(local.month)}/${local.year} ${two(local.hour)}:${two(local.minute)}';
  }

  Widget _version(String label, String value) => Column(
    crossAxisAlignment: CrossAxisAlignment.start,
    children: [
      Text(label, style: Theme.of(context).textTheme.bodySmall),
      const SizedBox(height: 4),
      Text(value, style: Theme.of(context).textTheme.titleMedium),
    ],
  );

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: _updates,
      builder: (context, _) {
        final release = _updates.latest;
        final checking = _updates.status == UaiSentinelaUpdateStatus.checking;
        final canCheck = !checking && !_updates.downloading && !_updates.readyToInstall && !_updates.changingDownload;
        final published = release ?? (_updates.history.isEmpty ? null : _updates.history.first);
        final verified = _updates.status == UaiSentinelaUpdateStatus.upToDate || _updates.status == UaiSentinelaUpdateStatus.available;
        final status = _updates.readyToInstall ? 'APK verificado' : _updates.downloading ? 'Download em andamento' : switch (_updates.status) {
          UaiSentinelaUpdateStatus.idle => 'Ainda não consultado',
          UaiSentinelaUpdateStatus.checking => 'Consultando GitHub…',
          UaiSentinelaUpdateStatus.upToDate => published == null ? 'Nenhuma release encontrada' : 'Nenhuma atualização mais recente',
          UaiSentinelaUpdateStatus.available => 'Atualização encontrada',
          UaiSentinelaUpdateStatus.error => 'Falha na consulta',
        };
        return Scaffold(
          appBar: UaiSentinelaModuleHeader(title: 'Atualizações', actions: [
            IconButton(tooltip: 'Verificar atualizações', onPressed: canCheck ? () => unawaited(_updates.check()) : null, icon: const Icon(Icons.refresh)),
          ]),
          body: SafeArea(child: ListView(
            padding: const EdgeInsets.fromLTRB(UaiSentinelaSpacing.md, 8, UaiSentinelaSpacing.md, 28),
            children: [
                Card(child: Padding(
                  padding: const EdgeInsets.all(UaiSentinelaSpacing.md),
                  child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
                    LayoutBuilder(builder: (context, constraints) {
                      final installed = _version('Instalada', '${AppMetadata.version}+${AppMetadata.build}');
                      final remote = _version(verified ? 'Última publicada' : 'Última conhecida', published == null ? '—' : '${published.version}+${published.build}');
                      if (constraints.maxWidth < 260 || MediaQuery.textScalerOf(context).scale(14) > 18) {
                        return Column(crossAxisAlignment: CrossAxisAlignment.start, children: [installed, const SizedBox(height: 8), remote]);
                      }
                      return Row(crossAxisAlignment: CrossAxisAlignment.start, children: [Expanded(child: installed), const SizedBox(width: 10), Expanded(child: remote)]);
                    }),
                    const Divider(height: 22),
                    Row(children: [Icon(_updates.status == UaiSentinelaUpdateStatus.upToDate && published != null ? Icons.check_circle_outline : Icons.info_outline), const SizedBox(width: 10), Expanded(child: Text(status))]),
                    if (_updates.checkedAt != null) ...[
                      const SizedBox(height: 6),
                      Text('Última consulta: ${_formatDate(_updates.checkedAt!)} · cache de até 1 min', style: Theme.of(context).textTheme.bodySmall),
                    ],
                  ]),
                )),
                Card(child: Column(children: [
                  SwitchListTile(
                    contentPadding: const EdgeInsets.symmetric(horizontal: UaiSentinelaSpacing.md, vertical: 4),
                    title: const Text('Download automático'),
                    subtitle: const Text('Baixar em segundo plano; instalação manual.'),
                    value: _updates.autoDownload,
                    onChanged: !_updates.preferencesLoaded || _updates.changingDownload ? null : (value) => unawaited(_updates.setAutomatic(value)),
                  ),
                  const Divider(height: 1, indent: 16, endIndent: 16),
                  SwitchListTile(
                    contentPadding: const EdgeInsets.symmetric(horizontal: UaiSentinelaSpacing.md, vertical: 4),
                    title: const Text('Baixar somente por Wi-Fi'),
                    subtitle: const Text('Sem roaming; Wi-Fi não tarifado.'),
                    value: _updates.wifiOnly,
                    onChanged: !_updates.preferencesLoaded || _updates.downloading || _updates.readyToInstall || _updates.changingDownload ? null : _updates.setWifiOnly,
                  ),
                ])),
                if (checking) ...[
                  const LinearProgressIndicator(),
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
                          Text('Detalhes do APK',
                              style: Theme.of(context).textTheme.titleMedium),
                          const SizedBox(height: 6),
                          if (release.size > 0)
                            Text('APK ${release.architectureLabel} · ${_size(release.size)}'),
                          Text(release.notesSummary, maxLines: 3, overflow: TextOverflow.ellipsis),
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
                if (_updates.downloading) Card(child: Padding(
                  padding: const EdgeInsets.all(UaiSentinelaSpacing.md),
                  child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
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
                  ]),
                )),
                if (_updates.downloadError != null) ...[
                  const SizedBox(height: 8),
                  Text(_updates.downloadError!,
                      style: TextStyle(color: Theme.of(context).colorScheme.error)),
                ],
                if (_updates.readyToInstall &&
                    _updates.status == UaiSentinelaUpdateStatus.available) Card(child: Padding(
                  padding: const EdgeInsets.all(UaiSentinelaSpacing.md),
                  child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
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
                  ]),
                )),
                if (_installMessage != null) ...[
                  const SizedBox(height: 8),
                  Text(_installMessage!),
                ],
                const SizedBox(height: 20),
                const UaiSentinelaSectionHeading(title: 'Histórico de versões', subtitle: 'Até 40 releases publicadas no GitHub.'),
                if (_updates.historyError != null) Text(_updates.historyError!),
                if (_updates.history.isEmpty) const Text('Histórico ainda indisponível.'),
                for (final item in _updates.history)
                  Card(child: ExpansionTile(
                    key: ValueKey(item.tag),
                    tilePadding: const EdgeInsets.symmetric(horizontal: UaiSentinelaSpacing.md, vertical: 4),
                    title: Text('${item.version}+${item.build}'),
                    subtitle: Text(item.notesSummary, maxLines: 3, overflow: TextOverflow.ellipsis),
                    children: [Padding(padding: const EdgeInsets.all(12), child: SelectableText(item.notesForReading.isEmpty ? 'Sem notas descritivas nesta release.' : item.notesForReading)),
                      TextButton(onPressed: () => unawaited(_updates.openRelease(item.tag)), child: const Text('Consultar esta release no GitHub'))],
                  )),
                const SizedBox(height: 12),
                OutlinedButton.icon(
                  onPressed: () => unawaited(_updates.openReleases()),
                  icon: const Icon(Icons.open_in_new),
                  label: const Text('Abrir Releases no GitHub'),
                ),
                const SizedBox(height: 12),
                const Text('Instalação sempre manual e com a mesma assinatura. Cancelar bloqueia o download automático do mesmo build.'),
              ],
            )),
        );
      },
    );
  }
}
