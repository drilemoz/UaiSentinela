# Uai Sentinela 1.0.480+480

## 1.0.480+480 — Desempenho e memória

- Pesquisa da gaveta reaproveita resultados ao trocar de página e evita cópias desnecessárias.
- Cache de ícones mantém uma parcela limitada ao sair da HOME, com descarte sob pressão de memória.
- Menos atualizações redundantes da grade e consultas ao Android para o dock já configurado.
- Base exclusiva 1.0.479; geometria adaptativa, SDK 36, dependências, integração e workflow preservados.

[Notas](RELEASE-1.0.480.md) · [Validação](VALIDATION-1.0.480.md)

O cache retém até 25% do orçamento em onStop, sem tarefas ou callbacks pendentes. Pressão crítica e nível BACKGROUND descartam o cache; UI_HIDDEN limita a 256 KiB. O retorno restaura o orçamento e revincula as vistas. Alterações de pacote invalidam ícones e índice do catálogo. O cache não limita a memória total do processo.
