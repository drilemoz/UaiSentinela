import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/core/uaisentinela_design.dart';
import 'package:uaisentinela/widgets/uaisentinela_ui.dart';

void main() {
  testWidgets('modo principal preserva titulo, descricao e tags', (tester) async {
    var tapped = false;
    await tester.pumpWidget(
      MaterialApp(
        theme: UaiSentinelaTheme.build(
          brightness: Brightness.dark,
          seed: UaiSentinelaColors.cyan,
        ),
        home: Scaffold(
          body: UaiSentinelaModeCard(
            icon: Icons.videocam_rounded,
            title: 'Monitor ao vivo',
            subtitle: 'Acompanhe em tempo real.',
            accent: UaiSentinelaColors.cyan,
            tags: const ['IA local', 'Alertas'],
            onTap: () => tapped = true,
          ),
        ),
      ),
    );

    expect(find.text('Monitor ao vivo'), findsOneWidget);
    expect(find.text('IA local'), findsOneWidget);
    await tester.tap(find.text('Monitor ao vivo'));
    expect(tapped, isTrue);
  });

  testWidgets('acao rapida mantem rotulo visivel', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        home: Scaffold(
          body: SizedBox(
            width: 72,
            child: UaiSentinelaQuickAction(
              icon: Icons.monitor_heart_outlined,
              label: 'Diagnóstico',
              onTap: () {},
            ),
          ),
        ),
      ),
    );

    expect(find.text('Diagnóstico'), findsOneWidget);
  });


  // Regressão visual do redesign 1.0.115: os cards de modo precisam caber
  // em uma célula estreita da grade 2x2 sem overflow.
  testWidgets('modo compacto cabe em celula estreita da Home', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        theme: UaiSentinelaTheme.build(
          brightness: Brightness.dark,
          seed: UaiSentinelaColors.cyan,
        ),
        home: Scaffold(
          body: Center(
            child: SizedBox(
              width: 160,
              height: 112,
              child: UaiSentinelaModeCard(
                compact: true,
                icon: Icons.memory_rounded,
                title: 'ESP32',
                subtitle: 'Módulos e sensores',
                accent: UaiSentinelaColors.blue,
                onTap: () {},
              ),
            ),
          ),
        ),
      ),
    );

    expect(find.text('ESP32'), findsOneWidget);
    expect(find.text('Módulos e sensores'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });

  // O acesso rápido mais longo é usado como sentinela para telas estreitas.
  testWidgets('acao rapida Diagnostico cabe na grade responsiva', (tester) async {
    await tester.pumpWidget(
      MaterialApp(
        home: Scaffold(
          body: SizedBox(
            width: 58,
            height: 86,
            child: UaiSentinelaQuickAction(
              icon: Icons.monitor_heart_outlined,
              label: 'Diagnóstico',
              onTap: () {},
            ),
          ),
        ),
      ),
    );

    expect(find.text('Diagnóstico'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });
  for (final brightness in Brightness.values) {
    testWidgets('module header and shared card spacing in $brightness', (tester) async {
      var back = 0;
      var search = 0;
      var help = 0;
      var close = 0;
      final theme = UaiSentinelaTheme.build(
        brightness: brightness,
        seed: const Color(0xFF3B82F6),
      );
      expect(theme.cardTheme.margin, const EdgeInsets.symmetric(vertical: 5));
      await tester.pumpWidget(MaterialApp(
        theme: theme,
        home: Scaffold(
          appBar: UaiSentinelaModuleHeader(
            title: 'Módulo',
            onBack: () => back++,
            onSearch: () => search++,
            onHelp: () => help++,
            onClose: () => close++,
          ),
        ),
      ));
      expect(tester.getCenter(find.byTooltip('Voltar')).dx,
          greaterThan(tester.getCenter(find.text('Módulo')).dx));
      await tester.tap(find.byTooltip('Voltar'));
      await tester.tap(find.byTooltip('Pesquisar'));
      await tester.tap(find.byTooltip('Ajuda'));
      await tester.tap(find.byTooltip('Fechar'));
      expect([back, search, help, close], [1, 1, 1, 1]);
      expect(tester.takeException(), isNull);
    });
  }
}
