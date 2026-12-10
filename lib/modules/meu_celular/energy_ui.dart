import 'package:flutter/material.dart';

const energyGreen = Color(0xff006b60);
const energyAccent = Color(0xff159b78);

/// Keeps the energy screens faithful to the reference without changing the launcher theme.
class EnergyTheme extends StatelessWidget {
  const EnergyTheme({super.key, required this.child});
  final Widget child;
  @override
  Widget build(BuildContext context) {
    final base = Theme.of(context);
    final dark = base.brightness == Brightness.dark;
    final colors = base.colorScheme.copyWith(primary: dark ? const Color(0xff53dcc8) : energyGreen, onPrimary: dark ? const Color(0xff06111e) : Colors.white, surface: dark ? base.colorScheme.surface : Colors.white, outlineVariant: dark ? base.colorScheme.outlineVariant : const Color(0xffdddddd));
    final background = dark ? base.scaffoldBackgroundColor : const Color(0xfff9f9f9);
    return Theme(data: base.copyWith(
      colorScheme: colors, scaffoldBackgroundColor: background,
      appBarTheme: base.appBarTheme.copyWith(backgroundColor: background, surfaceTintColor: Colors.transparent),
      filledButtonTheme: FilledButtonThemeData(style: FilledButton.styleFrom(backgroundColor: colors.primary, foregroundColor: colors.onPrimary, minimumSize: const Size(0,48), shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(13)))),
      outlinedButtonTheme: OutlinedButtonThemeData(style: OutlinedButton.styleFrom(minimumSize: const Size(0,48), shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(13)), side: BorderSide(color: colors.outlineVariant))),
      chipTheme: base.chipTheme.copyWith(shape: const StadiumBorder(), side: BorderSide(color: colors.outlineVariant), selectedColor: colors.primary.withValues(alpha: .09), backgroundColor: colors.surface),
    ), child: child);
  }
}

/// Visual tokens scoped to the energy module, independent of launcher cards.
class EnergyPanel extends StatelessWidget {
  const EnergyPanel({super.key, required this.child, this.selected = false, this.onTap, this.padding = const EdgeInsets.all(14)});
  final Widget child;
  final bool selected;
  final VoidCallback? onTap;
  final EdgeInsets padding;
  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    final shape = RoundedRectangleBorder(borderRadius: BorderRadius.circular(14), side: BorderSide(color: selected ? energyAccent : colors.outlineVariant, width: selected ? 2 : 1));
    return Material(color: colors.surface, shape: shape, clipBehavior: Clip.antiAlias,
      child: InkWell(onTap: onTap, child: Padding(padding: padding, child: child)));
  }
}

class EnergyGrid extends StatelessWidget {
  const EnergyGrid({super.key, required this.children});
  final List<Widget> children;
  @override
  Widget build(BuildContext context) => LayoutBuilder(builder: (context, constraints) {
    final columns = constraints.maxWidth >= 280 && MediaQuery.textScalerOf(context).scale(14) <= 21 ? 2 : 1;
    final width = (constraints.maxWidth - (columns - 1) * 8) / columns;
    return Wrap(spacing: 8, runSpacing: 8, children: [for (final child in children) SizedBox(width: width, child: child)]);
  });
}

String energyKindLabel(String kind) => switch (kind) {
  'Solar' => 'Painel solar', 'Elétrico' => 'Carregador', 'Livre' => 'Teste personalizado', _ => kind,
};
IconData energyKindIcon(String kind) => switch (kind) {
  'Solar' => Icons.wb_sunny_outlined, 'Power Bank' => Icons.battery_charging_full_rounded,
  'Elétrico' => Icons.power_outlined, 'Descarga' => Icons.battery_alert_outlined, _ => Icons.tune,
};
Color energyKindColor(String kind) => switch (kind) {
  'Solar' => const Color(0xffd69b26), 'Power Bank' => energyAccent,
  'Elétrico' => const Color(0xff4588c9), 'Descarga' => const Color(0xffd16d48), _ => const Color(0xff777777),
};
String energyDate(DateTime? date) {
  if (date == null) return 'Data indisponível';
  String two(int value) => value.toString().padLeft(2, '0');
  return '${two(date.day)}/${two(date.month)}/${date.year} · ${two(date.hour)}:${two(date.minute)}';
}

class EnergyKindPicker extends StatelessWidget {
  const EnergyKindPicker({super.key, required this.kind, required this.onChanged});
  final String kind;
  final ValueChanged<String> onChanged;
  Widget _item(BuildContext context, String value, String subtitle, {bool wide = false}) {
    final icon = Icon(energyKindIcon(value), color: energyKindColor(value), size: 29);
    final text = Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Text(energyKindLabel(value), style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700)), const SizedBox(height: 4), Text(subtitle, style: Theme.of(context).textTheme.bodySmall)]);
    final check = kind == value ? const Icon(Icons.check_circle, color: energyAccent, size: 18) : const SizedBox(width: 18);
    return EnergyPanel(selected: kind == value, onTap: () => onChanged(value), child: wide
      ? Row(children: [icon, const SizedBox(width: 12), Expanded(child: text), check])
      : Column(crossAxisAlignment: CrossAxisAlignment.start, children: [Row(children: [icon, const Spacer(), check]), const SizedBox(height: 10), text]));
  }
  @override
  Widget build(BuildContext context) => Column(children: [EnergyGrid(children: [
    _item(context, 'Solar', 'Carregamento solar'), _item(context, 'Power Bank', 'Bateria portátil'),
    _item(context, 'Elétrico', 'Tomada ou USB'), _item(context, 'Descarga', 'Consumo do aparelho'),
  ]), const SizedBox(height: 8), _item(context, 'Livre', 'Configuração livre', wide: true)]);
}

class EnergyDurationPicker extends StatelessWidget {
  const EnergyDurationPicker({super.key, required this.minutes, required this.onChanged});
  final int minutes;
  final ValueChanged<int> onChanged;
  @override
  Widget build(BuildContext context) => Wrap(spacing: 5, runSpacing: 4, children: [
    for (final value in [5, 15, 30, 60, 120, 0]) ChoiceChip(label: Text(value == 0 ? 'Livre' : value >= 60 ? '${value ~/ 60} ${value == 60 ? 'hora' : 'horas'}' : '$value min'), selected: minutes == value, onSelected: (_) => onChanged(value), showCheckmark: false),
  ]);
}

/// Measured points only. Null readings and sampling gaps break the line.
class EnergyCurrentChart extends StatelessWidget {
  const EnergyCurrentChart({super.key, required this.points});
  final List<({int ms, double? ma})> points;
  @override
  Widget build(BuildContext context) {
    final valid = points.where((p) => p.ma != null).toList();
    if (valid.length < 2) return const Padding(padding: EdgeInsets.symmetric(vertical: 24), child: Center(child: Text('Aguardando leituras suficientes…')));
    final values = valid.map((p) => p.ma!);
    final low = values.reduce((a,b) => a < b ? a : b);
    final high = values.reduce((a,b) => a > b ? a : b);
    return Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
      Text('${valid.last.ma!.toStringAsFixed(0)} mA', style: Theme.of(context).textTheme.titleLarge),
      const SizedBox(height: 8),
      Text('${high.toStringAsFixed(0)} mA', style: Theme.of(context).textTheme.bodySmall),
      SizedBox(height: 150, child: CustomPaint(painter: _CurrentPainter(points, low, high, Theme.of(context).colorScheme.outlineVariant), child: const SizedBox.expand())),
      Text('${low.toStringAsFixed(0)} mA', style: Theme.of(context).textTheme.bodySmall),
      Row(mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [Text('${points.first.ms ~/ 60000} min'), Text('${points.last.ms ~/ 60000} min')]),
    ]);
  }
}
class _CurrentPainter extends CustomPainter {
  _CurrentPainter(this.points, this.low, this.high, this.grid);
  final List<({int ms, double? ma})> points;
  final double low, high;
  final Color grid;
  @override
  void paint(Canvas canvas, Size size) {
    final guide = Paint()..color = grid..strokeWidth = 1;
    for (var i = 0; i <= 4; i++) { final y = size.height * i / 4; canvas.drawLine(Offset(0,y), Offset(size.width,y), guide); }
    final path = Path();
    final span = (points.last.ms - points.first.ms).clamp(1, 1 << 40);
    final range = high == low ? 1.0 : high - low;
    var open = false;
    int? previous;
    for (final point in points) {
      if (point.ma == null) { open = false; continue; }
      final x = (point.ms - points.first.ms) / span * size.width;
      final y = high == low ? size.height / 2 : size.height - (point.ma! - low) / range * size.height;
      if (!open || (previous != null && point.ms - previous > 30000)) { path.moveTo(x,y); } else { path.lineTo(x,y); }
      open = true; previous = point.ms;
    }
    canvas.drawPath(path, Paint()..color = const Color(0xff377cf7)..style = PaintingStyle.stroke..strokeWidth = 2.5..strokeCap = StrokeCap.round);
  }
  @override
  bool shouldRepaint(covariant _CurrentPainter oldDelegate) => true;
}
