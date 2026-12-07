# Uai Sentinela 1.0.445+445 — Energia e telemetria compartilhadas

- Bateria e temperatura da HOME e Saúde do sistema reutilizam amostras recentes do leitor existente.
- RAM e armazenamento usam um único leitor nativo compartilhado.
- Painel rápido de energia encaminha ao Meu celular, preservando amostras novas nos testes e alertas.

A HOME e a tela Saúde do sistema usam `BatteryReader.sharedSnapshot`, com idade máxima de 1 s pelo relógio monotônico. Leituras explícitas do Meu celular, monitor de alertas e compartilhamento continuam usando `snapshot` fresco; o botão Atualizar da HOME também força leitura nova. Uma leitura fresca alimenta o cache das interfaces sem alterar timestamps. Eventos explícitos invalidam o cache. Falhas não retornam uma amostra antiga. O leitor `SharedDeviceResources` coleta RAM disponível/total e volume interno disponível/total, reutilizando um snapshot por até 2 s; falhas isoladas retornam null, nunca zero inventado. PSS do próprio processo e CPU permanecem separados, pois têm semântica distinta. O diálogo rápido mantém a periodicidade anterior e inclui um acesso à tela existente Meu celular, sem novo timer, serviço, permissão ou histórico. O módulo de câmera transmissora mantém sua telemetria específica; não houve consolidação de todos os sensores. O ganho físico de bateria e latência depende de medições.

Base: 1.0.444. Próxima etapa: 1.0.446 (diagnósticos compartilhados).
