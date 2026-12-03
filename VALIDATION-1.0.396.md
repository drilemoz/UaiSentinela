# Validação 1.0.396
- 32 contratos estáticos do módulo Meu celular aprovados; verificar também saída dos testes de assinatura e distribuição.
- Versionamento sincronizado. SDK Flutter/Android indisponível; não houve compilação, Flutter Analyze nem teste de execução em aparelho.
- Teste nativo é separado do teste Flutter anterior. Monitoramento e teste nativo usam o mesmo serviço e não podem ser iniciados simultaneamente.
- Amostragem solicitada a cada 15 segundos; suspensão do Android pode atrasar coleta, conclusão e notificação. Dados ausentes não são inventados.
- Histórico contínuo somente enquanto o serviço explicitamente autorizado estiver ativo; testes preservados em arquivos privados separados (40 mais recentes). Sem GPS no histórico.
