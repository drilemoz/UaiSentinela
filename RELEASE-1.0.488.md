# Uai Sentinela 1.0.488+488

## 1.0.488+488 — Posição e largura dos widgets

- Widgets externos por página ou compartilhados entre todas as páginas da HOME.
- Largura horizontal de 25% a 100% e alinhamento individual, respeitando os limites do provedor.
- Migração do registro local sem alterar IDs, altura ou ordem dos widgets existentes.
- Base exclusiva 1.0.487; integração AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.488.md) · [Validação](VALIDATION-1.0.488.md)

Abra Widgets externos e selecione Página, largura e alinhamento. A posição é pelo número da página; os widgets continuam em uma área vertical rolável acima da grade, sem ocupação de células. Novos widgets começam na página atual; os antigos ficam compartilhados. Se a página deixar de existir, o widget aparece na última página disponível.
