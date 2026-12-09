# Uai Sentinela 1.0.545+545

Base 544; etapa final da fila inicial.

- Consolidação dos gestos: coordenadas compartilhadas para toques e arrastes, cancelamento seguro de soltura deslocada e diagnóstico consistente da área.
- Refatoração do estado visual pressionado e conferência das posições salvas da HOME e dock em memória após arrastar.

A conferência das preferências após apply() é em memória; não comprova escrita durável. Não altera o comportamento de copiar atalhos entre HOME e dock. A abertura externa mantém o serviço do Android, sem contornar falhas de segurança. Validação física pendente.
