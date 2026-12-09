import 'dart:async';

import 'package:flutter/material.dart';

import '../core/uaisentinela_design.dart';

import '../widgets/uaisentinela_ui.dart';

import '../models/storage_policy.dart';
import '../models/video_source_config.dart';
import '../services/app_settings_service.dart';
import '../services/backup_export_service.dart';
import '../services/storage_management_service.dart';
import '../utils/storage_size_formatter.dart';
import '../widgets/help_button.dart';

class StorageBackupScreen extends StatefulWidget {
  const StorageBackupScreen({super.key});

  @override
  State<StorageBackupScreen> createState() => _StorageBackupScreenState();
}

class _StorageBackupScreenState extends State<StorageBackupScreen> {
  final _settings = AppSettingsService.instance;
  final _storage = const StorageManagementService();
  final _backup = const BackupExportService();
  PersistedMonitorProfile? _profile;
  StorageUsage? _usage;
  late StoragePolicy _policy;
  bool _busy = false;
  bool _loadFailed = false;

  @override
  void initState() {
    super.initState();
    unawaited(_load());
  }

  Future<void> _load() async {
    if (mounted) setState(() => _loadFailed = false);
    try {
      final profile = await _settings.initialize();
      final usage = await _storage.usage();
      if (!mounted) return;
      setState(() {
        _profile = profile;
        _policy = profile.settings.storagePolicy;
        _usage = usage;
      });
    } catch (_) {
      if (mounted) setState(() => _loadFailed = true);
    }
  }

  Future<void> _savePolicy() async {
    final current = _profile;
    if (current == null) return;
    final next = PersistedMonitorProfile(source: current.source, settings: current.settings.copyWith(storagePolicy: _policy));
    await _settings.saveProfile(next);
    _profile = next;
    if (mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Política de armazenamento salva.')));
  }

  Future<void> _cleanup() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        scrollable: true,
        title: const Text('Limpar arquivos antigos?'),
        content: const Text('Eventos e mídias antigos que excedem a política selecionada serão removidos. Essa ação não pode ser desfeita.'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(dialogContext, false), child: const Text('Cancelar')),
          FilledButton(onPressed: () => Navigator.pop(dialogContext, true), child: const Text('Limpar')),
        ],
      ),
    );
    if (!mounted || confirmed != true || _busy) return;
    setState(() => _busy = true);
    try {
      final removed = await _storage.cleanup(_policy);
      final usage = await _storage.usage();
      if (!mounted) return;
      setState(() => _usage = usage);
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$removed evento(s) antigo(s) removido(s).')));
    } catch (_) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Não foi possível concluir a limpeza.')));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _run(Future<String> Function() operation, String success) async {
    setState(() => _busy = true);
    try {
      final path = await operation();
      if (!mounted) return;
      showDialog<void>(context: context, builder: (_) => AlertDialog(scrollable: true, title: Text(success), content: SelectableText(path), actions: [TextButton(onPressed: () => Navigator.pop(context), child: const Text('OK'))]));
    } catch (error) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Falha: $error')));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _restore() async {
    setState(() => _busy = true);
    List<String> backups;
    try {
      backups = await _backup.listSettingsBackups();
    } catch (error) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Falha ao listar backups: $error')));
      return;
    } finally {
      if (mounted) setState(() => _busy = false);
    }
    if (!mounted) return;
    if (backups.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Nenhum backup local foi encontrado.')),
      );
      return;
    }
    final path = await showDialog<String>(
      context: context,
      builder: (context) => SimpleDialog(
        title: const Text('Escolha um backup'),
        children: backups
            .take(12)
            .map(
              (item) => SimpleDialogOption(
                onPressed: () => Navigator.pop(context, item),
                child: Padding(
                  padding: const EdgeInsets.symmetric(vertical: 6),
                  child: Row(
                    children: [
                      const Icon(Icons.restore_rounded),
                      const SizedBox(width: 10),
                      Expanded(child: Text(_backupName(item))),
                    ],
                  ),
                ),
              ),
            )
            .toList(growable: false),
      ),
    );
    if (path == null || !mounted || !await _confirmRestore()) return;
    if (!mounted) return;
    setState(() => _busy = true);
    try {
      await _backup.restoreSettingsBackup(path);
      await _load();
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Configurações restauradas.')),
        );
      }
    } catch (error) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Não foi possível restaurar: $error')),
        );
      }
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<bool> _confirmRestore() async {
    return await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        scrollable: true,
        title: const Text('Restaurar backup?'),
        content: const Text('As configurações presentes no arquivo substituirão as atuais. Aplicativos instalados, mídia e IDs de widgets externos não serão alterados.'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancelar')),
          FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Restaurar')),
        ],
      ),
    ) ?? false;
  }

  Future<void> _importFile() async {
    setState(() => _busy = true);
    try {
      final bytes = await _backup.pickSettingsBackup();
      if (bytes == null || !mounted || !await _confirmRestore()) return;
      if (!mounted) return;
      await _backup.restoreSettingsBytes(bytes);
      await _load();
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Backup restaurado.')));
    } catch (error) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Não foi possível restaurar: $error')));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _exportFile() async {
    setState(() => _busy = true);
    try {
      final saved = await _backup.exportSettingsBackup();
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(saved == null ? 'Exportação não concluída; a cópia local foi criada.' : 'Backup exportado.')));
    } catch (error) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Falha na exportação: $error')));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  String _backupName(String path) {
    final normalized = path.replaceAll('\\', '/');
    final name = normalized.split('/').last;
    return name
        .replaceFirst('monitor_backup_', '')
        .replaceFirst('.json', '')
        .replaceAll('_', ' ');
  }

  @override
  Widget build(BuildContext context) {
    if (_loadFailed) {
      return Scaffold(
        appBar: const UaiSentinelaModuleHeader(title: 'Armazenamento e backup'),
        body: SafeArea(child: Center(child: SingleChildScrollView(
          padding: const EdgeInsets.all(UaiSentinelaSpacing.md),
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            const Text('Não foi possível consultar o armazenamento.'),
            TextButton(onPressed: _load, child: const Text('Tentar novamente')),
          ]),
        ))),
      );
    }
    if (_profile == null || _usage == null) return const Scaffold(appBar: UaiSentinelaModuleHeader(title: 'Armazenamento e backup'), body: Center(child: CircularProgressIndicator()));
    return Scaffold(
      appBar: const UaiSentinelaModuleHeader(
        title: 'Armazenamento e backup',
        actions: [
          HelpButton(
            title: 'Armazenamento e backup',
            message: 'Veja quanto espaço o Uai Sentinela usa, defina o limite de fotos e vídeos e crie backups ou exportações locais.',
          ),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.fromLTRB(UaiSentinelaSpacing.md, UaiSentinelaSpacing.sm, UaiSentinelaSpacing.md, 24),
        children: [
          Card(child: Padding(padding: const EdgeInsets.all(UaiSentinelaSpacing.md), child: Row(children: [const Icon(Icons.storage_rounded), const SizedBox(width: 10), Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Text(StorageSizeFormatter.formatBytes(_usage!.mediaBytes), style: const TextStyle(fontSize: 22, fontWeight: FontWeight.w900)), Text('${_usage!.files} arquivo(s) de histórico e mídia', style: Theme.of(context).textTheme.bodySmall)]))]))),
          const SizedBox(height: UaiSentinelaSpacing.sm),
          const UaiSentinelaSectionHeading(title: 'Retenção e limpeza'),
          Card(child: SwitchListTile(value: _policy.autoCleanup, onChanged: (v) => setState(() => _policy = _policy.copyWith(autoCleanup: v)), title: const Text('Limpeza automática', style: TextStyle(fontWeight: FontWeight.w800)), subtitle: const Text('Remove eventos antigos respeitando retenção e limite de espaço.'))),
          _slider('Reter por', '${_policy.retentionDays} dias', _policy.retentionDays.toDouble(), 1, 365, (v) => setState(() => _policy = _policy.copyWith(retentionDays: v.round()))),
          _slider('Limite para fotos e vídeos', StorageSizeFormatter.formatMebibytes(_policy.maxStorageMb), _policy.maxStorageMb.toDouble(), 128, 4096, (v) => setState(() => _policy = _policy.copyWith(maxStorageMb: v.round()))),
          Wrap(spacing: 8, runSpacing: 8, children: [
            FilledButton.icon(onPressed: _busy ? null : _savePolicy, icon: const Icon(Icons.save_outlined), label: const Text('Salvar política')),
            OutlinedButton.icon(onPressed: _busy ? null : _cleanup, icon: const Icon(Icons.cleaning_services_outlined), label: const Text('Limpar agora')),
          ]),
          const SizedBox(height: UaiSentinelaSpacing.lg),
          const UaiSentinelaSectionHeading(title: 'Backup e restauração', subtitle: 'Backups locais ficam nos documentos do aplicativo.'),
          if (_busy) const LinearProgressIndicator(),
          _Action(icon: Icons.backup_outlined, title: 'Criar backup geral local', subtitle: 'Perfil de monitoramento, tema e organização da HOME. Credenciais e mídia ficam fora.', onTap: _busy ? null : () => _run(_backup.createSettingsBackup, 'Backup criado')),
          _Action(icon: Icons.restore_rounded, title: 'Restaurar backup local', subtitle: 'Escolha um dos backups locais criados pelo aplicativo.', onTap: _busy ? null : _restore),
          _Action(icon: Icons.ios_share, title: 'Exportar backup geral', subtitle: 'Escolha onde salvar uma cópia JSON portátil.', onTap: _busy ? null : _exportFile),
          _Action(icon: Icons.file_open_outlined, title: 'Importar backup de arquivo', subtitle: 'Aceita também os backups anteriores da HOME ou do monitoramento.', onTap: _busy ? null : _importFile),
          const SizedBox(height: UaiSentinelaSpacing.sm),
          const UaiSentinelaSectionHeading(title: 'Histórico e mídia'),
          _Action(icon: Icons.file_download_outlined, title: 'Exportar eventos', subtitle: 'Cria pasta com eventos.json, fotos e vídeos associados.', onTap: _busy ? null : () => _run(_backup.exportEvents, 'Eventos exportados')),
        ],
      ),
    );
  }

  Widget _slider(String title, String value, double current, double min, double max, ValueChanged<double> onChanged) => Card(child: Padding(padding: const EdgeInsets.fromLTRB(14, 12, 14, 8), child: Column(children: [Row(children: [Expanded(child: Text(title, style: const TextStyle(fontWeight: FontWeight.w800))), Text(value, style: const TextStyle(fontWeight: FontWeight.w900))]), Slider(value: current.clamp(min, max).toDouble(), min: min, max: max, divisions: ((max - min) ~/ (max > 1000 ? 64 : 1)).clamp(1, 364).toInt(), onChanged: onChanged)])));
}

class _Action extends StatelessWidget {
  const _Action({required this.icon, required this.title, required this.subtitle, required this.onTap});
  final IconData icon; final String title; final String subtitle; final VoidCallback? onTap;
  @override
  Widget build(BuildContext context) => Card(child: ListTile(enabled: onTap != null, onTap: onTap, leading: Icon(icon), title: Text(title, style: const TextStyle(fontWeight: FontWeight.w800)), subtitle: Text(subtitle), trailing: const Icon(Icons.chevron_right_rounded)));
}
