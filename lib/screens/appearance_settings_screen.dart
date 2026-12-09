import '../core/uaisentinela_design.dart';
import 'dart:async';

import 'package:flutter/material.dart';

import '../services/appearance_settings_service.dart';
import '../widgets/uaisentinela_ui.dart';
import '../widgets/uaisentinela_settings_ui.dart';
import '../widgets/help_button.dart';

class AppearanceSettingsScreen extends StatelessWidget {
  const AppearanceSettingsScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final appearance = AppearanceSettingsService.instance;
    return AnimatedBuilder(
      animation: appearance,
      builder: (context, _) => Scaffold(
        appBar: const UaiSentinelaModuleHeader(title: 'Aparência'),
        body: ListView(
          padding: const EdgeInsets.fromLTRB(16, 12, 16, 28),
          children: [
            const UaiSentinelaSectionHeading(
              title: 'Tema',
              subtitle: 'Escolha o tema geral do Sentinela e da tela inicial.',
            ),
            const SizedBox(height: 10),
            LayoutBuilder(builder: (context, constraints) => SegmentedButton<AppThemePreference>(
              direction: constraints.maxWidth < 360 || MediaQuery.textScalerOf(context).scale(14) > 16
                  ? Axis.vertical : Axis.horizontal,
              segments: const [
                ButtonSegment(
                  value: AppThemePreference.system,
                  icon: Icon(Icons.settings_brightness_outlined),
                  label: Text('Sistema'),
                ),
                ButtonSegment(
                  value: AppThemePreference.light,
                  icon: Icon(Icons.light_mode_outlined),
                  label: Text('Claro'),
                ),
                ButtonSegment(
                  value: AppThemePreference.dark,
                  icon: Icon(Icons.dark_mode_outlined),
                  label: Text('Escuro'),
                ),
              ],
              selected: <AppThemePreference>{appearance.themePreference},
              onSelectionChanged: (selection) {
                unawaited(appearance.setThemePreference(selection.first));
              },
            )),
            const SizedBox(height: 24),
            const UaiSentinelaSectionHeading(
              title: 'Cor principal',
              subtitle: 'Compartilhada com a tela inicial.',
              trailing: HelpButton(title: 'Cor principal', message: 'Os controles do sistema Android podem manter as próprias cores.'),
            ),
            const SizedBox(height: 10),
            ...AppAccentColor.values.map(
              (color) => _AccentTile(
                color: color,
                selected: appearance.accentColor == color,
                onTap: () => unawaited(appearance.setAccentColor(color)),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _AccentTile extends StatelessWidget {
  const _AccentTile({
    required this.color,
    required this.selected,
    required this.onTap,
  });

  final AppAccentColor color;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final preview = switch (color) {
      AppAccentColor.turquoise => const Color(0xFF20BFA9),
      AppAccentColor.blue => const Color(0xFF3B82F6),
      AppAccentColor.purple => const Color(0xFF8B5CF6),
      AppAccentColor.orange => const Color(0xFFF59E0B),
    };
    final label = switch (color) {
      AppAccentColor.turquoise => 'Turquesa',
      AppAccentColor.blue => 'Azul',
      AppAccentColor.purple => 'Roxo',
      AppAccentColor.orange => 'Laranja',
    };
    return Card(
      margin: const EdgeInsets.symmetric(vertical: UaiSentinelaSpacing.sm / 2),
      child: UaiSentinelaSettingsTile(
        icon: Icons.palette_outlined,
        onTap: onTap,
        selected: selected,
        leading: Container(
          width: 34,
          height: 34,
          decoration: BoxDecoration(color: preview, shape: BoxShape.circle),
        ),
        title: label,
        trailing: selected
            ? Icon(Icons.check_circle_rounded, color: Theme.of(context).colorScheme.primary)
            : const Icon(Icons.circle_outlined),
      ),
    );
  }
}
