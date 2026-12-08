# Uai Sentinela 1.0.489+489

## 1.0.489+489 — Widgets nas células da HOME

- Posicionamento de widgets externos em retângulos de células livres da HOME.
- Ocupação conjunta com atalhos: conflitos e incompatibilidades preservam o widget na área anterior.
- Seleção de tamanho e posição por página; migração do registro local sem perder vínculos.
- Base exclusiva 1.0.488; integração AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.489.md) · [Validação](VALIDATION-1.0.489.md)

Abra Widgets externos, escolha um widget redimensionável nas duas direções e selecione Posicionar nas células da HOME. Escolha tamanho em células e posição na página atual. Os widgets existentes permanecem na área vertical até a escolha explícita. Quando há conflito ou tamanho incompatível, o widget retorna à área vertical, sem excluir atalhos ou vínculos. O arraste direto do widget ainda não está implementado.
