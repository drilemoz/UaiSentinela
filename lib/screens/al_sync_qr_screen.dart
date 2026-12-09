import 'dart:async';

import 'package:flutter/material.dart';

import '../widgets/uaisentinela_ui.dart';
import 'package:flutter/services.dart';
import 'package:mobile_scanner/mobile_scanner.dart';

/// Scanner isolated from the other camera pairing formats. No network calls.
class AlSyncQrScreen extends StatefulWidget {
  const AlSyncQrScreen({super.key});

  @override
  State<AlSyncQrScreen> createState() => _AlSyncQrScreenState();
}

class _AlSyncQrScreenState extends State<AlSyncQrScreen> {
  static const _channel = MethodChannel('uaisentinela/al_sync_qr');
  final _controller = MobileScannerController(
    formats: const [BarcodeFormat.qrCode],
  );
  final _pattern = RegExp(r'^alsistemas-sync-v1:[a-f0-9]{32}\.[a-f0-9]{64}$');
  bool _busy = false;
  String _message = 'Aponte para o convite gerado no painel AL Sistemas.';

  Future<void> _capture(BarcodeCapture capture) async {
    if (_busy) return;
    for (final barcode in capture.barcodes) {
      final raw = barcode.rawValue;
      if (raw == null || !_pattern.hasMatch(raw) || raw.length != 116) continue;
      _busy = true;
      try {
        await _controller.stop();
        await _channel.invokeMethod<void>('scanned', raw);
      } catch (_) {
        if (mounted) {
          setState(() => _message = 'Não foi possível ler o convite. Volte e cole o código.');
        }
      }
      return;
    }
    if (mounted && _message != 'QR incompatível. Use o convite do AL Sistemas.') {
      setState(() => _message = 'QR incompatível. Use o convite do AL Sistemas.');
    }
  }

  @override
  void dispose() {
    unawaited(_controller.dispose());
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: const UaiSentinelaModuleHeader(title: 'Vincular ao AL Sistemas'),
    body: SafeArea(child: Column(children: [
      Expanded(child: MobileScanner(controller: _controller, onDetect: _capture)),
      Padding(padding: const EdgeInsets.all(16), child: Text(_message, textAlign: TextAlign.center)),
      const Padding(padding: EdgeInsets.symmetric(horizontal: 16), child: Text('A leitura apenas preenche o convite. A conexão exige sua confirmação.')),
      TextButton(onPressed: () async { await _channel.invokeMethod<void>('cancel'); }, child: const Text('Cancelar / usar código manual')),
    ])),
  );
}
