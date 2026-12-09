import 'package:flutter/material.dart';

import '../core/uaisentinela_design.dart';

/// Shared compact settings rows and collapsible sections.
class UaiSentinelaSettingsSection extends StatelessWidget {
  const UaiSentinelaSettingsSection({
    super.key,
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.children,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final List<Widget> children;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Card(
      margin: const EdgeInsets.only(bottom: UaiSentinelaSpacing.sm),
      clipBehavior: Clip.antiAlias,
      child: ExpansionTile(
        key: PageStorageKey<String>(title),
        initiallyExpanded: false,
        leading: Container(
          width: 42,
          height: 42,
          decoration: BoxDecoration(
            color: scheme.primary.withValues(alpha: 0.10),
            borderRadius: BorderRadius.circular(UaiSentinelaRadii.control),
          ),
          child: Icon(icon, color: scheme.primary),
        ),
        title: Text(title, style: const TextStyle(fontWeight: FontWeight.w900)),
        subtitle: Text(subtitle),
        childrenPadding: const EdgeInsets.fromLTRB(UaiSentinelaSpacing.sm, 0, UaiSentinelaSpacing.sm, UaiSentinelaSpacing.sm),
        children: children,
      ),
    );
  }
}

class UaiSentinelaSettingsTile extends StatelessWidget {
  const UaiSentinelaSettingsTile({
    super.key,
    required this.icon,
    required this.title,
    this.subtitle,
    required this.onTap,
    this.leading,
    this.trailing,
    this.selected = false,
  });

  final IconData icon;
  final String title;
  final String? subtitle;
  final VoidCallback onTap;
  final Widget? leading;
  final Widget? trailing;
  final bool selected;

  @override
  Widget build(BuildContext context) => ListTile(
        onTap: onTap,
        selected: selected,
        contentPadding: const EdgeInsets.symmetric(horizontal: UaiSentinelaSpacing.md, vertical: 0),
        leading: leading ?? Icon(icon, color: Theme.of(context).colorScheme.primary),
        title: Text(title, style: const TextStyle(fontWeight: FontWeight.w600)),
        subtitle: subtitle == null ? null : Text(subtitle!),
        trailing: trailing ?? const Icon(Icons.chevron_right_rounded),
      );
}
