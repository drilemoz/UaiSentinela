# Uai Sentinela 1.0.503+503

Base: ZIP local 1.0.502 (pubspec confirmado).

## 1.0.503+503 — Módulos na gaveta de aplicativos

- Os 14 módulos internos do Sentinela aparecem na gaveta junto aos aplicativos, em todos os modos de exibição.
- Pesquisa por nome, descrição e categoria; ícones nativos imediatos e navegação pelo catálogo existente.
- Atalhos internos não são aplicativos instalados: não há desinstalação ou fixação automática na tela inicial nesta etapa.

## Arquitetura

`LauncherModuleTiles` converte o catálogo tipado em entradas virtuais somente para a gaveta. Não registra Activities, não chama PackageManager para os ícones internos e não modifica a persistência da HOME. Toque abre o destino existente; toque longo apresenta informações e ação Abrir. O adaptador existente fornece os modos vertical, horizontal e lista, além de pesquisa sem acentos e índice alfabético. A etapa 504 tratará a persistência, pastas e dock.
