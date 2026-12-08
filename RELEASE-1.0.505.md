# Uai Sentinela 1.0.505+505

Base: ZIP local 1.0.504.

## 1.0.505+505 — Correção do layout inicial da gaveta

- Corrigida a altura das células ao abrir a gaveta de aplicativos, antes de exibir a primeira página.
- A grade normal é recalculada após o layout definitivo; a pesquisa mantém seu próprio espaçamento.
- Preservados os módulos, atalhos, pastas, dock e as opções de aparência.

## Diagnóstico e arquitetura

As capturas mostram a pesquisa fechada e a primeira página com células mais baixas que as demais. O código reutilizava a altura anterior da HOME ao renderizar a gaveta e podia notificar o adaptador durante o layout do GridView. A nova passagem antes do desenho recalcula a geometria com as dimensões finais, revalida a paginação e força o rebind fora do onLayout. O filtro é aplicado somente com pesquisa aberta. A personalização dos módulos fica para a próxima versão.
