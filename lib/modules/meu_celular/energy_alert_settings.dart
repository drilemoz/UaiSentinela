import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class EnergyAlertSettings {
  const EnergyAlertSettings(this.low, this.hot);
  final int low, hot;
  static const _channel = MethodChannel('uaisentinela/native');
  static Future<EnergyAlertSettings> load() async {
    final raw = await _channel.invokeMapMethod<String, int>('myPhoneAlertSettings');
    return EnergyAlertSettings((raw?['low'] ?? 15).clamp(5,40).toInt(), (raw?['hot'] ?? 45).clamp(35,60).toInt());
  }
  static Future<void> edit(BuildContext context) async {
    try {
      final settings = await load();
      if (!context.mounted) return;
      int low = settings.low, hot = settings.hot;
      final ok = await showDialog<bool>(context: context,builder: (context) => StatefulBuilder(builder: (context,setState) => AlertDialog(scrollable: true, title: const Text('Limites de alerta'),content: Column(mainAxisSize: MainAxisSize.min,children: [
        Text('Bateria baixa: $low%'),Slider(value: low.toDouble(),min: 5,max: 40,divisions: 35,onChanged: (v) => setState(() => low = v.round())),
        Text('Temperatura elevada: $hot °C'),Slider(value: hot.toDouble(),min: 35,max: 60,divisions: 25,onChanged: (v) => setState(() => hot = v.round())),
        const Text('Usados nos alertas locais e na consulta remota. Não são limites de segurança do fabricante.'),
      ]),actions: [TextButton(onPressed: () => Navigator.pop(context,false),child: const Text('Cancelar')),FilledButton(onPressed: () => Navigator.pop(context,true),child: const Text('Salvar'))])));
      if (ok != true || !context.mounted) return;
      if (await _channel.invokeMethod<bool>('myPhoneSetAlertSettings',{'low':low,'hot':hot}) != true) throw StateError('Não salvo');
      if (context.mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Limites salvos.')));
    } catch (_) { if (context.mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Configuração indisponível.'))); }
  }
}
