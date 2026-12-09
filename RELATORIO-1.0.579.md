# Uai Sentinela — Relatório 1.0.579+579

## Etapas 578 e 579

- Cabeçalho de configurações e gaveta: ícones desenhados por vetores em Canvas, 24 dp em controles de 48 dp, contraste do tema; título ao lado em telas amplas e em linha separada nas estreitas. Pesquisa global recolhida. Botão voltar à direita; na raiz de configurações fica oculto.
- Pastas da HOME e gaveta: mesma preferência por ID, modo tela inteira como padrão, popup limitado à altura disponível, fundo branco, grade 64 dp, engrenagem e X; pesquisa retirada apenas na abertura de pasta, não nos seletores de adição/remoção ou pesquisa global. Lista explícita de organização preservada.
- Ordem A–Z, Z–A, mais usados, recentes e manual para pastas pessoais (padrão preservado). Sentinela automática começa A–Z, sem manual porque o catálogo é dinâmico. Ordenação não modifica membros. Contagem registra seleções de atalhos feitas pelo launcher, não confirma abertura ou permanência em apps; sem permissões novas ou envio de métricas. A ordenação considera as seleções a partir desta versão. Configurações da gaveta: pastas primeiro ou misturadas; índice 32 acrescentado sem alterar os demais.
- Backup de apresentação incluído na lista de chaves permitidas, métricas de uso não exportadas. Reset do launcher restaura preferências padrão. A opção de fundo branco sobrepõe a opacidade anterior nas pastas por exigência da etapa 579.
- Refatoração geral pausada; alterações concentradas em componentes existentes e três novos componentes pequenos. Os outros cabeçalhos de módulos Flutter/nativos serão revisados nas próximas etapas específicas, não abrangidos por esta entrega.

# Validação 1.0.579+579

- Base: ZIP 1.0.577+577 verificado; GitHub main 1.0.575+575; busca no Drive nas duas contas não encontrou ZIP posterior.
- Versionamento e catálogo: verificadores `check_release_consistency.py` e `check_version_sync.py` aprovados.
- Suite estática do launcher: 606 testes aprovados, incluindo 4 novos contratos. Dez contratos históricos atualizados para refletir a mudança intencional de cabeçalho, novos controles e configurações de pastas; preservadas as demais verificações.
- Kotlin/JVM: 20 verificações comportamentais da política real de ordenação, padrões, contagem, limites de tamanho do popup e não mutação dos membros. Não são testes da UI Android.
- `tool/verify_project.sh`: executado; testes iniciais aprovados, mas execução interrompida pelo limite de execução do ambiente. Resultado integral não confirmado.
- Flutter/Android SDK e adb indisponíveis. `flutter analyze`, `flutter test`, compilação, instalação, aparência e interação física pendentes.
- Sem alteração do workflow APK, SDK 36, assinatura, roteamento 577, gestos ou catálogo de módulos. Espelhos Kotlin sincronizados. Sem publicação remota; retenção do Drive não executada, nenhum ZIP anterior apagado.

## Testes no dispositivo
1. Abrir configurações raiz e subcategoria: lupa recolhida, voltar à direita só na subcategoria, X e ajuda; verificar tamanho/contraste e ausência de sobreposição em retrato e paisagem.
2. Abrir Sentinela pela HOME/gaveta; engrenagem permite tela inteira ou popup, sem busca na pasta. Conferir grade 64 dp e rolagem. Alterar preferências em uma superfície e conferir na outra, reiniciar o processo.
3. Pasta pessoal: confirmar organização manual preexistente, modificar ordem A–Z/Z–A/mais usados/recentes/manual, voltar ao modo manual sem perder membros. Conferir renomear, mover, excluir, adicionar, remover e lista opcional.
4. Alterar posição das pastas em Configurações > Gaveta de aplicativos > Posição das pastas na gaveta; conferir rolagem, pesquisa global e ocultos.
5. Repetir os testes de abertura da 577 em todos os módulos e após cancelamento de menu. Ainda pendente a comprovação física do bug histórico.
6. Exportar/importar backup local e conferir preferências de apresentação; contagens de uso permanecem apenas locais, excluídas do backup.

## Medidas por arquivo (577 → 579)

| Arquivo | Linhas antes | Linhas depois | KiB antes | KiB depois |
|---|---:|---:|---:|---:|
| `ARCHITECTURE.md` | 4303 | 4310 | 422.83 | 423.22 |
| `CHANGELOG.md` | 4897 | 4904 | 433.46 | 433.85 |
| `README.md` | 4241 | 4248 | 360.47 | 360.86 |
| `RELEASE-1.0.579.md` | 0 | 6 | 0.00 | 0.47 |
| `VALIDATION.md` | 3 | 3 | 0.14 | 0.14 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherActivity.kt` | 2793 | 2795 | 150.48 | 151.28 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherAppNamesDialog.kt` | 177 | 176 | 11.39 | 11.74 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherBackup.kt` | 130 | 131 | 6.98 | 7.08 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherBackupPolicy.kt` | 72 | 77 | 5.61 | 5.99 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherDrawerFolders.kt` | 39 | 41 | 2.20 | 2.48 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherExpandedFolder.kt` | 49 | 54 | 2.35 | 2.77 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherFolderDialogs.kt` | 151 | 147 | 8.43 | 8.31 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherFolderPreferences.kt` | 0 | 47 | 0.00 | 3.12 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherFolderPreferencesPolicy.kt` | 0 | 30 | 0.00 | 1.78 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherHeaderIcons.kt` | 0 | 40 | 0.00 | 2.75 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherSettingsMenu.kt` | 132 | 126 | 7.41 | 7.38 |
| `app_identity.json` | 10 | 10 | 0.34 | 0.34 |
| `github-manager.json` | 16 | 16 | 0.35 | 0.35 |
| `lib/core/app_metadata.dart` | 9 | 9 | 0.27 | 0.27 |
| `lib/screens/app_info_history_panels.dart` | 984 | 986 | 14.87 | 14.90 |
| `lib/screens/app_info_screen_components.dart` | 1829 | 1838 | 78.38 | 78.79 |
| `lib/services/geoapify_map_search_service.dart` | 152 | 152 | 6.01 | 6.01 |
| `lib/services/geoapify_poi_service.dart` | 179 | 179 | 7.90 | 7.90 |
| `lib/services/map_cycling_route_service.dart` | 543 | 543 | 23.40 | 23.40 |
| `lib/services/map_destination_search_service.dart` | 1289 | 1289 | 49.41 | 49.41 |
| `lib/services/map_weather_service.dart` | 853 | 853 | 28.01 | 28.01 |
| `lib/services/offline_map_service.dart` | 1359 | 1359 | 45.12 | 45.12 |
| `lib/services/route_explorer_service.dart` | 1436 | 1436 | 51.09 | 51.09 |
| `lib/services/update_news_catalog.dart` | 28 | 28 | 0.92 | 0.92 |
| `lib/widgets/map_navigation_3d_view.dart` | 1187 | 1187 | 38.03 | 38.03 |
| `pubspec.yaml` | 45 | 45 | 1.05 | 1.05 |
| `tool/android/launcher_home/LauncherActivity.kt` | 2793 | 2795 | 150.48 | 151.28 |
| `tool/android/launcher_home/LauncherAppNamesDialog.kt` | 177 | 176 | 11.39 | 11.74 |
| `tool/android/launcher_home/LauncherBackup.kt` | 130 | 131 | 6.98 | 7.08 |
| `tool/android/launcher_home/LauncherBackupPolicy.kt` | 72 | 77 | 5.61 | 5.99 |
| `tool/android/launcher_home/LauncherDrawerFolders.kt` | 39 | 41 | 2.20 | 2.48 |
| `tool/android/launcher_home/LauncherExpandedFolder.kt` | 49 | 54 | 2.35 | 2.77 |
| `tool/android/launcher_home/LauncherFolderDialogs.kt` | 151 | 147 | 8.43 | 8.31 |
| `tool/android/launcher_home/LauncherFolderPreferences.kt` | 0 | 47 | 0.00 | 3.12 |
| `tool/android/launcher_home/LauncherFolderPreferencesPolicy.kt` | 0 | 30 | 0.00 | 1.78 |
| `tool/android/launcher_home/LauncherHeaderIcons.kt` | 0 | 40 | 0.00 | 2.75 |
| `tool/android/launcher_home/LauncherSettingsMenu.kt` | 132 | 126 | 7.41 | 7.38 |
| `tool/kotlin_tests/LauncherFolderPreferences579Test.kt` | 0 | 29 | 0.00 | 2.09 |
| `tool/test_launcher_454.py` | 28 | 28 | 2.24 | 2.26 |
| `tool/test_launcher_compact_drawer_490.py` | 24 | 24 | 2.16 | 2.21 |
| `tool/test_launcher_components_478.py` | 37 | 37 | 2.51 | 2.53 |
| `tool/test_launcher_drawer_settings_472.py` | 27 | 27 | 2.03 | 2.08 |
| `tool/test_launcher_expanded_folder_567.py` | 28 | 28 | 1.94 | 2.00 |
| `tool/test_launcher_folder_preferences_579.py` | 0 | 33 | 0.00 | 2.00 |
| `tool/test_launcher_folders_497.py` | 25 | 25 | 1.72 | 1.74 |
| `tool/test_launcher_opacity_486.py` | 26 | 26 | 2.22 | 2.25 |
| `tool/test_launcher_refactor_557.py` | 26 | 26 | 1.77 | 1.80 |
| `tool/test_launcher_settings_470.py` | 34 | 34 | 2.22 | 2.22 |
| `tool/test_launcher_updates_501.py` | 48 | 48 | 3.53 | 3.53 |
| `tool/version_baseline.json` | 6 | 6 | 0.23 | 0.21 |

## Progresso

4 de 8 etapas implementadas (50%); validação física pendente. Próxima entrega: 580–581.
