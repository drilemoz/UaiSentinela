# Uai Sentinela 1.0.439+439 — Desempenho e consumo energético

- Atualizações da HOME sob demanda, sem temporizador periódico quando não há telemetria visível.
- Menos consultas de memória e armazenamento, textos atualizados apenas quando mudam.
- Agrupamento de eventos de pacote para reduzir reconstruções do catálogo.

A política `LauncherRefreshPolicy` mantém um único agendamento da HOME em primeiro plano. Sem painel de energia, relógio do painel clássico ou widget interno de dados visíveis, não há tick periódico próprio da HOME. O relógio desktop usa o TextClock do Android; o relógio clássico acompanha a virada do minuto. A energia continua com intervalo máximo nominal de 15 s e atualização manual, a memória/armazenamento a cada 30 s e tempo ligado a cada 60 s (intervalos de consulta independentes para os widgets internos). Eventos de pacotes são agrupados com 350 ms de espera, invalidando resultados obsoletos e preservando a atualização na retomada. Sem novas permissões, serviços, alterações no SDK, dependências ou atualizador.
