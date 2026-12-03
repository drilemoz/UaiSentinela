# Validação 1.0.401+401

Base exclusiva: ZIP 1.0.400 desta conversa. Sem integração online ou alterações de assinatura, SDK, workflow ou atualizador.

- Cálculo Kotlin puro: 16 verificações executadas com sucesso (carga, descarga, média, dados inválidos, carga completa e sinal líquido).
- Contratos Python do indicador e dos recursos Android: 2 aprovados.
- `tool/check_version_sync.py` e `bash -n tool/bootstrap_android.sh`: aprovados.
- Teste Flutter de formatação de previsão acrescentado, não executado localmente.
- A previsão de descarga exige contador de carga válido; se faltar dado confiável, exibe “Previsão indisponível”. Em carga, o Android pode fornecer sua própria projeção. Valores variam com a potência e não são garantia.
- Ícone padrão do monitoramento: percentual numérico monocromático, com símbolo de bateria enquanto a leitura não estiver disponível. O launcher usa desenho vetorial dentro da área segura adaptativa; aparência exata depende do launcher e da máscara do aparelho.
- Flutter, Android SDK e APK real não validados neste ambiente. Confirmar análise, testes Flutter, build release e aparência das notificações e ícone no dispositivo.

- Suíte Python completa: 651 testes executados, 650 aprovados e 1 ignorado, sem falhas.

- Verificador completo `tool/verify_project.sh`: concluído com código 0.
