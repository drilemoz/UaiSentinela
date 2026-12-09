import 'dart:async';

import 'package:flutter/material.dart';

import '../core/uaisentinela_design.dart';

import '../widgets/uaisentinela_ui.dart';

import '../services/event_history_service.dart';
import '../services/statistics_service.dart';

class StatisticsScreen extends StatefulWidget {
  const StatisticsScreen({super.key});

  @override
  State<StatisticsScreen> createState() => _StatisticsScreenState();
}

class _StatisticsScreenState extends State<StatisticsScreen> {
  final _history = EventHistoryService.instance;
  final _statistics = const StatisticsService();
  Duration? _period = const Duration(days: 7);
  bool _loading = true;
  bool _loadFailed = false;

  @override
  void initState() {
    super.initState();
    unawaited(_load());
  }

  Future<void> _load() async {
    try {
      await _history.initialize();
      if (!mounted) return;
      setState(() {
        _loading = false;
        _loadFailed = false;
      });
    } catch (_) {
      if (!mounted) return;
      setState(() {
        _loading = false;
        _loadFailed = true;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) return const Scaffold(appBar: UaiSentinelaModuleHeader(title: 'Estatísticas'), body: Center(child: CircularProgressIndicator()));
    if (_loadFailed) {
      return Scaffold(
        appBar: const UaiSentinelaModuleHeader(title: 'Estatísticas'),
        body: Center(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              const Text('Não foi possível carregar o histórico.'),
              TextButton(
                onPressed: () {
                  setState(() => _loading = true);
                  unawaited(_load());
                },
                child: const Text('Tentar novamente'),
              ),
            ],
          ),
        ),
      );
    }
    final stats = _statistics.calculate(_history.events, period: _period);
    return Scaffold(
      appBar: const UaiSentinelaModuleHeader(title: 'Estatísticas'),
      body: ListView(
        padding: const EdgeInsets.fromLTRB(UaiSentinelaSpacing.md, UaiSentinelaSpacing.sm, UaiSentinelaSpacing.md, 24),
        children: [
          const UaiSentinelaSectionHeading(title: 'Período'),
          Wrap(spacing: 8, runSpacing: 4, children: [
            for (final item in const [('1', '24h'), ('7', '7 dias'), ('30', '30 dias'), ('all', 'Tudo')])
              ChoiceChip(
                label: Text(item.$2),
                selected: item.$1 == (_period == null ? 'all' : _period!.inDays.toString()),
                materialTapTargetSize: MaterialTapTargetSize.padded,
                onSelected: (_) => setState(() => _period = switch (item.$1) {'1' => const Duration(days: 1), '30' => const Duration(days: 30), 'all' => null, _ => const Duration(days: 7)}),
              ),
          ]),
          const SizedBox(height: UaiSentinelaSpacing.sm),
          LayoutBuilder(builder: (context, constraints) {
            final stacked = constraints.maxWidth < 320 || MediaQuery.textScalerOf(context).scale(14) > 18;
            final metrics = [
              _Metric(title: 'Eventos', value: '${stats.total}', icon: Icons.notifications_none_rounded),
              _Metric(title: 'Hoje', value: '${stats.today}', icon: Icons.today_outlined),
            ];
            return stacked ? Column(children: metrics) : Row(children: [Expanded(child: metrics.first), const SizedBox(width: 8), Expanded(child: metrics.last)]);
          }),
          _Metric(title: 'Horário de maior movimento', value: stats.busiestHour == null ? 'Sem dados' : '${stats.busiestHour.toString().padLeft(2, '0')}:00–${((stats.busiestHour! + 1) % 24).toString().padLeft(2, '0')}:00', icon: Icons.schedule_rounded),
          const SizedBox(height: 18),
          _Ranking(title: 'Por categoria', values: stats.byObject, icon: Icons.category_outlined),
          _Ranking(title: 'Por área', values: stats.byArea, icon: Icons.grid_view_rounded),
          _Ranking(title: 'Por câmera', values: stats.byCamera, icon: Icons.videocam_outlined),
          const SizedBox(height: 12),
          const Text('Movimento por hora', style: TextStyle(fontSize: 18, fontWeight: FontWeight.w900)),
          const SizedBox(height: 8),
          ...List<Widget>.generate(24, (hour) {
            final count = stats.byHour[hour] ?? 0;
            final maxValue = stats.byHour.values.fold<int>(1, (a, b) => a > b ? a : b);
            return Padding(
              padding: const EdgeInsets.symmetric(vertical: 3),
              child: Row(children: [SizedBox(width: 48, child: Text('${hour.toString().padLeft(2, '0')}h')), Expanded(child: LinearProgressIndicator(value: count / maxValue)), const SizedBox(width: 10), Text('$count', textAlign: TextAlign.end)]),
            );
          }),
        ],
      ),
    );
  }
}

class _Metric extends StatelessWidget {
  const _Metric({required this.title, required this.value, required this.icon});
  final String title;
  final String value;
  final IconData icon;
  @override
  Widget build(BuildContext context) => Card(child: Padding(padding: const EdgeInsets.all(UaiSentinelaSpacing.md), child: Row(children: [Icon(icon), const SizedBox(width: 10), Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Text(value, style: const TextStyle(fontSize: 22, fontWeight: FontWeight.w900)), Text(title, style: Theme.of(context).textTheme.bodySmall)]))])));
}

class _Ranking extends StatelessWidget {
  const _Ranking({required this.title, required this.values, required this.icon});
  final String title;
  final Map<String, int> values;
  final IconData icon;
  @override
  Widget build(BuildContext context) => Card(
        margin: const EdgeInsets.only(bottom: UaiSentinelaSpacing.sm),
        child: Padding(
          padding: const EdgeInsets.all(UaiSentinelaSpacing.md),
          child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Row(children: [Icon(icon), const SizedBox(width: 8), Expanded(child: Text(title, style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w900)))]), const SizedBox(height: 10), if (values.isEmpty) const Text('Sem dados no período.') else ...values.entries.take(8).map((entry) => Padding(padding: const EdgeInsets.symmetric(vertical: 3), child: Row(children: [Expanded(child: Text(entry.key)), Text('${entry.value}', style: const TextStyle(fontWeight: FontWeight.w900))])))]),
        ),
      );
}
