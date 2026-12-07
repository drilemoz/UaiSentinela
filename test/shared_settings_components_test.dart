import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:uaisentinela/core/uaisentinela_design.dart';
import 'package:uaisentinela/widgets/help_button.dart';
import 'package:uaisentinela/widgets/uaisentinela_settings_ui.dart';

void main() {
  for (final brightness in Brightness.values) {
    testWidgets('settings section and help in $brightness', (tester) async {
      var taps = 0;
      await tester.pumpWidget(MaterialApp(
        theme: UaiSentinelaTheme.build(brightness: brightness, seed: const Color(0xFF3B82F6)),
        home: Scaffold(body: ListView(children: [
          UaiSentinelaSettingsSection(
            icon: Icons.settings, title: 'Categoria', subtitle: 'Ajustes',
            children: [UaiSentinelaSettingsTile(
              icon: Icons.palette_outlined, title: 'Tema', selected: true,
              onTap: () => taps++,
            )],
          ),
          const HelpButton(title: 'Tema', message: 'Escolha sua aparência.'),
        ])),
      ));
      await tester.tap(find.text('Categoria'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Tema'));
      expect(taps, 1);
      await tester.tap(find.byTooltip('Ajuda: Tema'));
      await tester.pumpAndSettle();
      expect(find.text('Escolha sua aparência.'), findsOneWidget);
      await tester.tap(find.text('Entendi'));
      await tester.pumpAndSettle();
      expect(tester.takeException(), isNull);
    });
  }
}
