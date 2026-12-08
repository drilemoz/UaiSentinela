import 'package:flutter/material.dart';

/// Compact horizontal spacing without shrinking accessible touch targets.
const compactActionStyle = ButtonStyle(
  minimumSize: WidgetStatePropertyAll(Size(48, 48)),
  padding: WidgetStatePropertyAll(EdgeInsets.symmetric(horizontal: 10, vertical: 6)),
  visualDensity: VisualDensity.standard,
  tapTargetSize: MaterialTapTargetSize.padded,
);
