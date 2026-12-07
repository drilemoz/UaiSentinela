# Auditoria do launcher — 1.0.470

Base exclusiva ZIP 1.0.469+469. Referência interna: central AL Sistemas 1.0.469 e `LauncherDesign`; referência funcional Nova Launcher conforme escopo do usuário, sem inspeção externa nesta rodada. Inventário de código, não homologação visual no dispositivo.

| Área | Evidência na base | Próxima melhoria |
|---|---|---|
| Configurações principais | `LauncherActivity.showLauncherSettings`, 8 grupos e 22 ações; submenus `setItems` | Menu nativo reformado nesta versão; testar navegação, teclado e fontes ampliadas. |
| HOME e grade | `LauncherAppearanceDialog`, `LauncherGridPolicy`, `LauncherWorkspacePolicy`, `LauncherCellPolicy`, `LauncherFavorites`, `LauncherPagePolicy` | Separar controles de grade, tamanho, espaçamento, papel de parede e páginas por contexto. Preservar posições e chaves. |
| Gaveta e pesquisa | `LauncherDrawerPolicy`, `LauncherGridPolicy`, `LauncherActivity`; grade vertical, horizontal e lista, índice de busca | Configuração dedicada, prévia de modo, revisar ordenação e acessibilidade; testar listas longas. |
| Ícones e nomes | `LauncherIconPack`, `LauncherIcons`, `LauncherNames`, `LauncherNamePolicy`; tamanhos independentes | Separar pacote e nomes de grade; validar cache e ícones de fallback. |
| Pastas e toque prolongado | `LauncherFolders`, `LauncherFolderPolicy` e diálogos em `LauncherActivity` | Padronizar seletor e menus; preservar membros e nomes. |
| Dock e relógio | `LauncherDock`, `LauncherDockLayout`, `LauncherClockSurface`, `LauncherClockPolicy` | Configurações próprias e controles compactos. |
| Widgets | `LauncherWidgetSettings`, `LauncherExternalWidget`, `LauncherWidgetPickerAdapter`, `LauncherWidgetPolicy` | Substituir seletores genéricos, revisar nomes e ícones e confirmar redimensionamento. |
| Gestos e transições | `LauncherGestureSettings`, `LauncherGesturePolicy`, `LauncherGridPolicy` | Seletores consistentes, descrição breve e teste de conflitos com rolagem/drag. |
| Tema e UI Flutter | `LauncherDesign`, `SharedAppearancePolicy`, `lib/core/uaisentinela_design.dart`, `lib/widgets/uaisentinela_ui.dart` | Tokens já compartilhados; portar padrões de interação sem duplicar engine. |
| Desempenho e estabilidade | `LauncherMemoryPolicy`, `LauncherRefreshPolicy`, `LauncherActivity`, `LauncherDiagnostics` | Medir memória, latência e recriação em aparelho; não alegar ganhos sem medição. |
| Listas de apps | `LauncherSyncCenter`, `LauncherApps` e seletores na Activity | Central AL preservada; revisar demais listas de apps e manter identificador técnico apenas onde necessário. |
| Backup e integração | `LauncherBackup`, `LauncherBackupPolicy`, `LauncherSyncClient`, `LauncherSyncCenter`, `LauncherPeriodicSync` | Não alterar vínculo, credenciais, autorizações, escopo de coleta ou protocolo. |

## Componentes introduzidos
`LauncherSettingsUi`: título, rótulo, botão compacto, busca, linha de navegação, espaçamento, ajuda e estilo de diálogo, usando tokens existentes. `LauncherSettingsSearch`: adaptador da pesquisa local de `LauncherDrawerPolicy`. Menu e submenus agora compartilham o mesmo diálogo e filtragem; a pesquisa alcança os nomes das 22 ações, não os campos internos de cada editor. As telas de edição mantêm os controles e persistência originais.

## Plano de continuidade
1. Auditoria estática realizada; homologação visual pendente.
2. Componentes compartilhados iniciados; faltam variantes de ação, switches, seletores, seções e adoção nas demais telas.
3. Menu principal e submenus reformados; validar em aparelho.
4. Próximo: separar e reformar ajustes da HOME, sem alterar preferências nem comportamento da grade.
5–12. Gaveta, ícones, widgets/dock, gestos, diálogos, listas, desempenho e estabilização conforme o plano original.

Progresso estimado de implementação: 20% (etapas 1 e 3 executadas no código, etapa 2 parcial; não representa homologação).
