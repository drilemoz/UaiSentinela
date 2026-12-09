import 'package:flutter/material.dart';

import '../../widgets/uaisentinela_ui.dart';
import 'energy_export.dart';
import 'remote_energy_history.dart';

class RemoteEnergyHistoryScreen extends StatefulWidget {
  const RemoteEnergyHistoryScreen({super.key});
  @override
  State<RemoteEnergyHistoryScreen> createState() => _RemoteEnergyHistoryScreenState();
}
class _RemoteEnergyHistoryScreenState extends State<RemoteEnergyHistoryScreen> {
  List<Map<String,dynamic>> _rows = [];
  bool _busy = false;
  String? _error;
  @override
  void initState() { super.initState(); _load(); }
  Future<void> _load() async {
    if (_busy) return;
    setState(() { _busy = true; _error = null; });
    try { final rows = await RemoteEnergyHistory.instance.load(); if (mounted) setState(() => _rows = rows); }
    catch (_) { if (mounted) setState(() => _error = 'Histórico indisponível'); }
    finally { if (mounted) setState(() => _busy = false); }
  }
  Future<void> _export(String format) async {
    try { await EnergyExport.share(_rows, format); }
    catch (_) { if (mounted) setState(() => _error = 'Exportação indisponível'); }
  }
  Future<void> _clear() async {
    final ok = await showDialog<bool>(context: context,builder: (context) => AlertDialog(title: const Text('Apagar histórico remoto?'), actions: [TextButton(onPressed: () => Navigator.pop(context,false),child: const Text('Cancelar')),FilledButton(onPressed: () => Navigator.pop(context,true),child: const Text('Apagar'))]));
    if (!mounted || ok != true) return;
    try { await RemoteEnergyHistory.instance.clear(); await _load(); }
    catch (_) { if (mounted) setState(() => _error = 'Não foi possível apagar'); }
  }
  @override
  Widget build(BuildContext context) => Scaffold(appBar: UaiSentinelaModuleHeader(title: 'Histórico remoto',actions: [IconButton(onPressed: _busy ? null : _load,icon: const Icon(Icons.refresh))]),body: SafeArea(child: Column(children: [
    const Padding(padding: EdgeInsets.all(12),child: Text('Até 500 leituras de bateria autorizadas. Sem códigos de pareamento ou coordenadas.')),
    if (_busy) const LinearProgressIndicator(), if (_error != null) Text(_error!),
    Wrap(spacing: 8,children: [TextButton(onPressed: _busy || _rows.isEmpty ? null : () => _export('csv'),child: const Text('Exportar CSV')),TextButton(onPressed: _busy || _rows.isEmpty ? null : () => _export('json'),child: const Text('Exportar JSON')),TextButton(onPressed: _busy || _rows.isEmpty ? null : _clear,child: const Text('Apagar'))]),
    Expanded(child: ListView.builder(itemCount: _rows.length,itemBuilder: (_,i) {final row = _rows[i];return ListTile(title: Text('${row['alias']} · ${row['levelPercent'] ?? '—'}%'),subtitle: Text('${row['currentMa'] ?? '—'} mA · ${row['temperatureC'] ?? '—'} °C\n${row['receivedAt'] ?? '—'}'));})),
  ])));
}
