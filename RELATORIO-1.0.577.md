# Uai Sentinela — entrega 1.0.577+577

## Escopo e decisões

Etapas 576 e 577 do plano anexado; demais etapas não iniciadas. Refatoração geral pausada. O código da 575 e AGENTS.md foram analisados antes das mudanças. O pubspec da branch main consultada no GitHub retornou 1.0.575+575. A pasta Uai Sentinela consultada no Drive não apresentou ZIP mais novo.

### 577 — abertura dos atalhos
O diagnóstico recuperado de 1.0.571+571, Android 12, mostra eventos 19–28 com cancelamento e rejeição do toque seguinte; 43–44 mostram solicitação interna e retorno ao launcher sem registro de MainActivity retomada naquele trecho. Não demonstra a causa, crash ou pressão de RAM. A amostra PSS isolada não permite comparação conclusiva. Na 575 a política pura de gesto já passou no teste de cancelamento seguido de novo toque; não foi possível reproduzir a sequência física. Preservamos a correção de limpeza de gesto, sem duplicá-la. A tarefa de MainActivity recebe afinidade própria, mantendo singleTop; o despacho usa NEW_TASK e SINGLE_TOP. O mailbox local tem token e origem, invalidação seletiva, consulta do token vigente, recibo por resultado e proteção contra recibo atrasado. Flutter registra resultado de navegação após aceitação pelo observador; bloqueio por modo e rota já presente não são confundidos com abertura nova. A instrumentação diferencia pedido, despacho, recebimento, tratamento, novo intent e identidade de Activity; destinos nativos indicam diálogo mostrado. Retorno explícito HOME cancela o pedido pendente. O mailbox é local ao processo e expira: não reabre atalhos depois de morte do processo. A nova afinidade de tarefa exige teste de atualização com tarefa antiga existente, e todo fluxo real Android continua pendente.

### 576 — pasta na HOME
Marcador único e catálogo projetado pela mesma política da gaveta, sem copiar membros. Migração procura célula livre perto do GitHub Manager quando ainda identificável; não há coordenada histórica confiável no código, então usa primeira vaga segura, preferindo a página zero. Não substitui itens; reserva áreas de widgets e relógio, evita sobrescrever preferências inconsistentes e só cria uma página se necessário e possível. Na ausência de medição confiável do relógio da primeira página, prioriza outra página em vez de sobrepor. Sem vaga segura, não migra naquele momento. Flag de migração e marcador gravados juntos, inclusive suporte ao backup; remoção intencional mantém a flag. Dados existentes são preservados por desenho, sujeitos a validação física.

# Validação 1.0.577+577

- Base local e branch main GitHub: 1.0.575+575. Pasta Drive consultada sem ZIP mais recente.
- `python3 tool/check_version_sync.py`: aprovado; metadados e novidades sincronizados.
- `python3 -m unittest discover -s tool -p 'test_launcher*.py' -q`: **602 testes aprovados** (598 anteriores + 4 novos contratos estáticos).
- Kotlin/JVM, código real das políticas puras 577: **165 verificações aprovadas** (26 novas, 114 recibos, 25 gestos e abertura). Não são testes de Activity Android.
- Kotlin/JVM, fontes originais 575: **142 verificações aprovadas** (3 gesto isolado, 114 recibos, 25 gestos/abertura). O gesto isolado após cancelamento não reproduziu a falha histórica; a interação Android completa não foi reproduzida.
- `bash tool/verify_project.sh`: iniciado e com verificações parciais aprovadas; execução integral não confirmada até o empacotamento. Não equivale a Flutter analyze/test.
- SDK 36, workflow APK e assinatura preservados; `LauncherIconGesture.kt` não mudou. Espelhos Kotlin conferidos.
- Flutter SDK, Android SDK e adb indisponíveis neste ambiente. `flutter analyze`, `flutter test`, compilação Android, instalação e validação no Moto G60/API 31 permanecem pendentes. Nenhuma alegação de correção física confirmada.
- Nenhuma publicação ou alteração remota foi realizada. Retenção do Drive não aplicada: sem upload verificado, nenhuma versão anterior removida.

## Roteiro físico pendente (575 e 577)
1. Na 575, repetir o cancelamento do menu por toque longo, arraste e toque seguinte; exportar diagnóstico. Comparar com a 577. Verificar os identificadores e o resultado dos pedidos.
2. Atualizar preservando dados. Conferir pasta Sentinela da HOME e da gaveta, itens ocultos, atalhos fixados, pastas próprias, widgets e relógio. Conferir ausência de duplicação após reinício. Remover a pasta da HOME, reiniciar e confirmar que não volta.
3. Testar HOME, dock, gaveta, pasta e menu de módulos. Cada atalho nativo (Energia, AL Sistemas, Relógio) e Flutter (Mapas, Viagens, Câmeras, Histórico, Meu celular, Ajustes, Saúde, Tema, Backup, Diagnóstico, Atualizações, Monitoramento, Galeria, Estatísticas). Verificar estados frio/quente, toque único, retorno, menu cancelado e navegação já existente/encoberta. Testar modo transmissor e permissões.
4. Verificar retorno após pressionar HOME, alternar recentes e reabrir; confirmar preservação de edições, pilha de navegação e dados. Capturar relatório local ao ocorrer erro. O log do Sentinela não confirma permanência de apps externos.

## Medidas dos arquivos alterados

Comparação direta dos bytes da base 575 com a entrega 577. KiB = 1024 bytes; linhas de texto por splitlines. Arquivos novos têm zero na coluna anterior. Espelhos aparecem individualmente. Este relatório é excluído da própria medição para evitar autorreferência.

| Arquivo | Linhas 575 → 577 | KiB 575 → 577 |
|---|---:|---:|
| `ARCHITECTURE.md` | 4296 → 4303 | 422.45 → 422.83 |
| `CHANGELOG.md` | 4890 → 4897 | 433.08 → 433.46 |
| `README.md` | 4234 → 4241 | 360.09 → 360.47 |
| `RELEASE-1.0.577.md` | 0 → 4 | 0.00 → 0.27 |
| `VALIDATION-1.0.577.md` | 0 → 17 | 0.00 → 2.55 |
| `VALIDATION.md` | 3 → 3 | 0.09 → 0.14 |
| `android/app/src/main/AndroidManifest.xml` | 149 → 149 | 7.94 → 7.96 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/AppDiagnostics.kt` | 402 → 402 | 23.05 → 23.10 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/MainActivity.kt` | 2161 → 2176 | 103.53 → 104.66 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherActivity.kt` | 2726 → 2793 | 146.25 → 150.48 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherBackup.kt` | 130 → 130 | 6.90 → 6.98 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherBackupPolicy.kt` | 72 → 72 | 5.52 → 5.61 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherDrawerFolderPolicy.kt` | 28 → 44 | 1.25 → 2.18 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherExternalWidget.kt` | 700 → 708 | 42.48 → 43.02 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherFavorites.kt` | 167 → 203 | 7.97 → 10.28 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherModuleRequest.kt` | 118 → 131 | 5.70 → 6.24 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherSentinelaHome.kt` | 0 → 42 | 0.00 → 2.63 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherSyncCenter.kt` | 707 → 708 | 50.17 → 50.21 |
| `app_identity.json` | 10 → 10 | 0.34 → 0.34 |
| `github-manager.json` | 16 → 16 | 0.35 → 0.35 |
| `lib/app/app.dart` | 481 → 500 | 16.28 → 17.25 |
| `lib/core/app_metadata.dart` | 9 → 9 | 0.27 → 0.27 |
| `lib/screens/app_info_history_panels.dart` | 982 → 984 | 14.84 → 14.87 |
| `lib/screens/app_info_screen_components.dart` | 1820 → 1829 | 77.98 → 78.38 |
| `lib/services/geoapify_map_search_service.dart` | 152 → 152 | 6.01 → 6.01 |
| `lib/services/geoapify_poi_service.dart` | 179 → 179 | 7.90 → 7.90 |
| `lib/services/map_cycling_route_service.dart` | 543 → 543 | 23.40 → 23.40 |
| `lib/services/map_destination_search_service.dart` | 1289 → 1289 | 49.41 → 49.41 |
| `lib/services/map_weather_service.dart` | 853 → 853 | 28.01 → 28.01 |
| `lib/services/offline_map_service.dart` | 1359 → 1359 | 45.12 → 45.12 |
| `lib/services/route_explorer_service.dart` | 1436 → 1436 | 51.09 → 51.09 |
| `lib/services/update_news_catalog.dart` | 28 → 28 | 0.87 → 0.92 |
| `lib/widgets/map_navigation_3d_view.dart` | 1187 → 1187 | 38.03 → 38.03 |
| `pubspec.yaml` | 45 → 45 | 1.05 → 1.05 |
| `tool/AndroidManifest.xml` | 149 → 149 | 7.94 → 7.96 |
| `tool/android/AppDiagnostics.kt` | 402 → 402 | 23.05 → 23.10 |
| `tool/android/MainActivity.kt` | 2161 → 2176 | 103.53 → 104.66 |
| `tool/android/launcher_home/LauncherActivity.kt` | 2726 → 2793 | 146.25 → 150.48 |
| `tool/android/launcher_home/LauncherBackup.kt` | 130 → 130 | 6.90 → 6.98 |
| `tool/android/launcher_home/LauncherBackupPolicy.kt` | 72 → 72 | 5.52 → 5.61 |
| `tool/android/launcher_home/LauncherDrawerFolderPolicy.kt` | 28 → 44 | 1.25 → 2.18 |
| `tool/android/launcher_home/LauncherExternalWidget.kt` | 700 → 708 | 42.48 → 43.02 |
| `tool/android/launcher_home/LauncherFavorites.kt` | 167 → 203 | 7.97 → 10.28 |
| `tool/android/launcher_home/LauncherModuleRequest.kt` | 118 → 131 | 5.70 → 6.24 |
| `tool/android/launcher_home/LauncherSentinelaHome.kt` | 0 → 42 | 0.00 → 2.63 |
| `tool/android/launcher_home/LauncherSyncCenter.kt` | 707 → 708 | 50.17 → 50.21 |
| `tool/kotlin_tests/LauncherHomeModule577Test.kt` | 0 → 48 | 0.00 → 2.88 |
| `tool/test_launcher_416.py` | 57 → 57 | 3.56 → 3.56 |
| `tool/test_launcher_422.py` | 51 → 53 | 4.33 → 4.43 |
| `tool/test_launcher_425.py` | 38 → 38 | 2.50 → 2.48 |
| `tool/test_launcher_442.py` | 46 → 46 | 2.83 → 2.84 |
| `tool/test_launcher_449.py` | 20 → 20 | 1.42 → 1.43 |
| `tool/test_launcher_454.py` | 28 → 28 | 2.20 → 2.24 |
| `tool/test_launcher_catalog_502.py` | 35 → 35 | 2.17 → 2.17 |
| `tool/test_launcher_clock_514.py` | 37 → 37 | 2.90 → 2.91 |
| `tool/test_launcher_clock_526.py` | 17 → 17 | 1.26 → 1.25 |
| `tool/test_launcher_home_module_577.py` | 0 → 43 | 0.00 → 1.95 |
| `tool/test_launcher_menu_528.py` | 26 → 27 | 1.87 → 2.07 |
| `tool/test_launcher_modules_drawer_503.py` | 39 → 39 | 2.39 → 2.40 |
| `tool/test_launcher_modules_workspace_504.py` | 36 → 36 | 2.45 → 2.45 |
| `tool/version_baseline.json` | 6 → 6 | 0.23 → 0.23 |

Inventário: 2394 arquivos da base; 55 alterados, 6 novos medidos, mais este relatório; nenhum removido. Workflow APK idêntico byte a byte à base.

## Progresso da fase

- 576: implementação e políticas testadas; instalação e migração real pendentes.
- 577: investigação, implementação e testes isolados concluídos; causa original e correção no dispositivo não confirmadas.
- 578–583: não iniciadas.
- 2 de 8 etapas implementadas (25% do escopo de implementação; não significa 25% de validação física).
