# Uai Sentinela 1.0.504+504

Base: ZIP local 1.0.503.

## 1.0.504+504 — Módulos na tela inicial, pastas e dock

- Os 14 módulos podem ser fixados na tela inicial, no dock e em pastas, sem criar novos aplicativos.
- Arraste os módulos da gaveta ou use o menu de atalhos para adicionar, mover e remover.
- Ícones locais em todas as superfícies e persistência compartilhada com os atalhos existentes.

## Arquitetura

O índice da HOME e da gaveta passa a conter os mesmos módulos virtuais. Identificadores sintéticos estáveis são armazenados no formato de ComponentName já usado por favoritos, dock e pastas, sem Activities novas. LauncherIcons resolve o catálogo local antes de consultar ícones do Android; o catálogo de aplicativos instalados continua separado para inventário e pré-aquecimento. O menu compartilha ações de organização, preservando informações e abertura específicas dos módulos, sem desinstalação. Nenhum atalho é fixado automaticamente. Renomeação e personalização individual de ícones de módulos ficam para a etapa 505.
