# Uai Sentinela 1.0.440+440 — Revisão de estabilidade

- Relatórios do launcher não aparecem após minimizar a HOME.
- Diagnóstico distingue instâncias simultâneas e registra o horário real dos eventos.
- Revisão de regressões e roteiro de teste de aplicativos recentes no Android 12.

A revisão mantém a API LauncherApps, a afinidade da HOME, os limites de cache e a temporização sob demanda. O diálogo de diagnóstico invalida pedidos visuais ao pausar, sem cancelar exportação explícita de TXT; os registros de ciclo de vida distinguem instâncias por identidade e removem instâncias destruídas. Os eventos guardam o horário de entrada na fila, não o de processamento. A causa do desaparecimento do ChatGPT não foi comprovada; o aplicativo só tem acesso a seus próprios dados de diagnóstico. Sem mudanças de SDK, permissões ou dependências.
