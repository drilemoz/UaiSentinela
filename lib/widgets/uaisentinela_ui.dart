import 'package:flutter/material.dart';

import '../core/uaisentinela_design.dart';

/// Module header: keep navigation on the right, without implicitly popping a root route.
/// Callers supply close only when their route owns a real close action.
class UaiSentinelaModuleHeader extends StatelessWidget implements PreferredSizeWidget {
  const UaiSentinelaModuleHeader({
    super.key,
    required this.title,
    this.titleContent,
    this.onBack,
    this.allowImplicitBack = true,
    this.backOnLeft = false,
    this.onSearch,
    this.onHelp,
    this.onClose,
    this.actions = const [],
  });

  final String title;
  final Widget? titleContent;
  final VoidCallback? onBack;
  final bool allowImplicitBack;
  final bool backOnLeft;
  final VoidCallback? onSearch;
  final VoidCallback? onHelp;
  final VoidCallback? onClose;
  final List<Widget> actions;

  @override
  Size get preferredSize => const Size.fromHeight(kToolbarHeight);

  @override
  Widget build(BuildContext context) {
    final canPop = Navigator.canPop(context);
    return AppBar(
      automaticallyImplyLeading: false,
      leading: backOnLeft && (onBack != null || (allowImplicitBack && canPop))
          ? BackButton(onPressed: onBack ?? () { Navigator.maybePop(context); }) : null,
      title: titleContent != null && MediaQuery.textScalerOf(context).scale(16) <= 19
          ? titleContent
          : Text(title, maxLines: 1, overflow: TextOverflow.ellipsis),
      actions: [
        ...actions,
        if (!backOnLeft && (onBack != null || (allowImplicitBack && canPop)))
          IconButton(tooltip: 'Voltar', icon: const Icon(Icons.arrow_back_rounded),
            onPressed: onBack ?? () { Navigator.maybePop(context); }),
        if (onSearch != null)
          IconButton(tooltip: 'Pesquisar', icon: const Icon(Icons.search_rounded), onPressed: onSearch),
        if (onHelp != null)
          IconButton(tooltip: 'Ajuda', icon: const Icon(Icons.help_outline_rounded), onPressed: onHelp),
        if (onClose != null)
          IconButton(tooltip: 'Fechar', icon: const Icon(Icons.close_rounded), onPressed: onClose),
      ],
    );
  }
}

class UaiSentinelaSectionHeading extends StatelessWidget {
  const UaiSentinelaSectionHeading({
    super.key,
    required this.title,
    this.subtitle,
    this.trailing,
  });

  final String title;
  final String? subtitle;
  final Widget? trailing;

  @override
  Widget build(BuildContext context) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                title,
                style: const TextStyle(
                  fontSize: 19,
                  fontWeight: FontWeight.w900,
                  letterSpacing: -0.2,
                ),
              ),
              if (subtitle != null) ...[
                const SizedBox(height: 3),
                Text(
                  subtitle!,
                  style: Theme.of(context).textTheme.bodySmall,
                ),
              ],
            ],
          ),
        ),
        if (trailing != null) ...[
          const SizedBox(width: 10),
          trailing!,
        ],
      ],
    );
  }
}

class UaiSentinelaSurfaceCard extends StatelessWidget {
  const UaiSentinelaSurfaceCard({
    super.key,
    required this.child,
    this.padding = const EdgeInsets.all(UaiSentinelaSpacing.md),
    this.onTap,
    this.borderColor,
    this.backgroundColor,
  });

  final Widget child;
  final EdgeInsetsGeometry padding;
  final VoidCallback? onTap;
  final Color? borderColor;
  final Color? backgroundColor;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final decoration = BoxDecoration(
      color: backgroundColor ?? scheme.surface,
      borderRadius: BorderRadius.circular(UaiSentinelaRadii.medium),
      border: Border.all(
        color: borderColor ?? scheme.outline.withValues(alpha: 0.16),
      ),
    );
    if (onTap == null) {
      return Container(padding: padding, decoration: decoration, child: child);
    }
    return Material(
      color: Colors.transparent,
      child: Ink(
        decoration: decoration,
        child: InkWell(
          onTap: onTap,
          borderRadius: BorderRadius.circular(UaiSentinelaRadii.medium),
          child: Padding(padding: padding, child: child),
        ),
      ),
    );
  }
}

class UaiSentinelaStatusPill extends StatelessWidget {
  const UaiSentinelaStatusPill({
    super.key,
    required this.label,
    this.icon,
    this.color,
    this.dense = false,
  });

  final String label;
  final IconData? icon;
  final Color? color;
  final bool dense;

  @override
  Widget build(BuildContext context) {
    final effectiveColor = color ?? Theme.of(context).colorScheme.primary;
    return Container(
      padding: EdgeInsets.symmetric(
        horizontal: dense ? 7 : 9,
        vertical: dense ? 3 : 6,
      ),
      decoration: BoxDecoration(
        color: effectiveColor.withValues(alpha: 0.12),
        borderRadius: BorderRadius.circular(UaiSentinelaRadii.pill),
        border: Border.all(color: effectiveColor.withValues(alpha: 0.24)),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          if (icon != null) ...[
            Icon(icon, size: dense ? 12 : 14, color: effectiveColor),
            SizedBox(width: dense ? 4 : 5),
          ],
          Text(
            label,
            style: TextStyle(
              color: effectiveColor,
              fontSize: dense ? 10 : 11,
              fontWeight: FontWeight.w800,
              height: dense ? 1.05 : null,
            ),
          ),
        ],
      ),
    );
  }
}

class UaiSentinelaModeCard extends StatelessWidget {
  const UaiSentinelaModeCard({
    super.key,
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.accent,
    required this.onTap,
    this.tags = const <String>[],
    this.compact = false,
    this.imageAsset,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final Color accent;
  final VoidCallback onTap;
  final List<String> tags;
  final bool compact;
  final String? imageAsset;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Material(
      color: Colors.transparent,
      child: Ink(
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(UaiSentinelaRadii.large),
          gradient: LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [
              accent.withValues(alpha: 0.24),
              accent.withValues(alpha: 0.08),
              scheme.surface,
            ],
          ),
          border: Border.all(color: accent.withValues(alpha: 0.38)),
        ),
        child: InkWell(
          onTap: onTap,
          borderRadius: BorderRadius.circular(UaiSentinelaRadii.large),
          child: Padding(
            padding: EdgeInsets.all(compact ? 9 : 18),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Container(
                      width: imageAsset != null
                          ? (compact ? 44 : 56)
                          : (compact ? 32 : 46),
                      height: imageAsset != null
                          ? (compact ? 44 : 56)
                          : (compact ? 32 : 46),
                      decoration: imageAsset == null
                          ? BoxDecoration(
                              color: accent.withValues(alpha: 0.16),
                              borderRadius:
                                  BorderRadius.circular(compact ? 10 : 15),
                            )
                          : null,
                      child: imageAsset == null
                          ? Icon(
                              icon,
                              color: accent,
                              size: compact ? 19 : 25,
                            )
                          : Image.asset(
                              imageAsset!,
                              fit: BoxFit.contain,
                              filterQuality: FilterQuality.medium,
                              semanticLabel: title,
                            ),
                    ),
                    const Spacer(),
                    Container(
                      width: compact ? 24 : 34,
                      height: compact ? 24 : 34,
                      decoration: BoxDecoration(
                        color: scheme.surface.withValues(alpha: 0.72),
                        shape: BoxShape.circle,
                      ),
                      child: Icon(
                        Icons.arrow_forward_rounded,
                        size: compact ? 14 : 19,
                      ),
                    ),
                  ],
                ),
                SizedBox(height: compact ? 3 : 18),
                Text(
                  title,
                  maxLines: compact ? 1 : null,
                  overflow: compact ? TextOverflow.ellipsis : null,
                  style: TextStyle(
                    fontSize: compact ? 14 : 19,
                    fontWeight: FontWeight.w900,
                    height: compact ? 1.08 : null,
                  ),
                ),
                SizedBox(height: compact ? 2 : 5),
                Text(
                  subtitle,
                  maxLines: compact ? 2 : null,
                  overflow: compact ? TextOverflow.ellipsis : null,
                  style: Theme.of(context).textTheme.bodySmall?.copyWith(
                        height: compact ? 1.15 : 1.35,
                        fontSize: compact ? 10 : null,
                      ),
                ),
                if (tags.isNotEmpty) ...[
                  SizedBox(height: compact ? 5 : 14),
                  Wrap(
                    spacing: compact ? 4 : 6,
                    runSpacing: compact ? 3 : 6,
                    children: [
                      for (final tag in tags)
                        UaiSentinelaStatusPill(
                          label: tag,
                          color: accent,
                          dense: compact,
                        ),
                    ],
                  ),
                ],
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class UaiSentinelaQuickAction extends StatelessWidget {
  const UaiSentinelaQuickAction({
    super.key,
    required this.icon,
    required this.label,
    required this.onTap,
  });

  final IconData icon;
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return LayoutBuilder(
      builder: (context, constraints) {
        final compact = constraints.maxWidth < 66;
        final short = constraints.maxHeight < 80;
        final iconBox = short ? 27.0 : (compact ? 30.0 : 34.0);
        return Material(
          color: Colors.transparent,
          child: Ink(
            decoration: BoxDecoration(
              color: scheme.surface,
              borderRadius: BorderRadius.circular(UaiSentinelaRadii.medium),
              border: Border.all(
                color: scheme.outline.withValues(alpha: 0.16),
              ),
            ),
            child: InkWell(
              onTap: onTap,
              borderRadius: BorderRadius.circular(UaiSentinelaRadii.medium),
              child: Padding(
                padding: EdgeInsets.symmetric(
                  horizontal: compact ? 3 : 7,
                  vertical: short ? 5 : (compact ? 7 : 8),
                ),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Container(
                      width: iconBox,
                      height: iconBox,
                      decoration: BoxDecoration(
                        color: scheme.primary.withValues(alpha: 0.12),
                        borderRadius: BorderRadius.circular(compact ? 9 : 10),
                      ),
                      child: Icon(
                        icon,
                        color: scheme.primary,
                        size: short ? 17 : (compact ? 17 : 19),
                      ),
                    ),
                    SizedBox(height: short ? 3 : (compact ? 5 : 6)),
                    Text(
                      label,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      textAlign: TextAlign.center,
                      style: TextStyle(
                        fontSize: short ? 9.5 : (compact ? 9.0 : 10.5),
                        fontWeight: FontWeight.w800,
                        height: 1.08,
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        );
      },
    );
  }
}
