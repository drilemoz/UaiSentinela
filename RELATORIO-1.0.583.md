# Uai Sentinela 1.0.583+583 — Relatório técnico

Data: 09/12/2026. Base cumulativa: 1.0.581+581.

## Escopo

- 582: relógio nativo e Flutter com atualização do clima no cabeçalho do cartão, estado de consulta e cache datado; bateria e AL Sistemas acessíveis pelo cartão inteiro. Mapas permanece no módulo próprio. Sincronização nativa com cabeçalho de fechamento e ações agrupadas, sem alterar as rotinas de autorização, envio ou coleta.
- 583: central nativa de energia em tela inteira rolável, barra de carga, estado, autonomia, métricas em cartões, avisos, horário de leitura, monitoramento e ações de economia/histórico/testes. Reaproveita LauncherEnergyReading, BatteryReader e BatteryWatchService. Potência líquida não é geração solar.

## Decisões e limites

- Mantidos tema claro/escuro e componentes existentes. O cartão Flutter de bateria abre Meu celular; o nativo abre a central de energia. O retorno nativo preserva a navegação anterior (fechar relógio antes de abrir detalhes). O primeiro cache meteorológico nativo pode depender da configuração em Mapas.
- O cartão AL Sistemas mostra estado local e recibo de envio; não supõe conexão ativa. A disposição dos controles foi alterada, não as permissões nem os consentimentos.
- Não foram adicionados gráficos fictícios nem nova coleta de bateria. Histórico e testes continuam no módulo Meu celular.
- Não há APK ou evidência de validação física. A refatoração geral continua pausada. Nenhuma publicação ou modificação do GitHub/Drive foi realizada.

## Medidas de arquivos

Linhas e KiB (1024 bytes), comparadas com os bytes reais do ZIP 581; arquivos de relatório e validação novos são listados abaixo separadamente.

| Arquivo | Linhas 581 → 583 | KiB 581 → 583 |
|---|---:|---:|
| `ARCHITECTURE.md` | 4317 → 4324 | 423.64 → 424.07 |
| `CHANGELOG.md` | 4911 → 4918 | 434.27 → 434.70 |
| `README.md` | 4255 → 4262 | 361.28 → 361.71 |
| `RELEASE-1.0.583.md` | 0 → 6 | 0.00 → 0.37 |
| `VALIDATION-1.0.583.md` | 0 → 18 | 0.00 → 2.49 |
| `VALIDATION.md` | 3 → 3 | 0.14 → 0.14 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherActivity.kt` | 2795 → 2798 | 151.28 → 151.40 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherClockDialog.kt` | 147 → 162 | 8.68 → 9.72 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherEnergyDialog.kt` | 106 → 153 | 5.58 → 8.92 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherHeaderIcons.kt` | 40 → 41 | 2.75 → 2.89 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherSyncCenter.kt` | 708 → 713 | 50.21 → 50.77 |
| `app_identity.json` | 10 → 10 | 0.34 → 0.34 |
| `github-manager.json` | 16 → 16 | 0.35 → 0.35 |
| `lib/core/app_metadata.dart` | 9 → 9 | 0.27 → 0.27 |
| `lib/screens/app_info_history_panels.dart` | 988 → 990 | 14.93 → 14.96 |
| `lib/screens/app_info_screen_components.dart` | 1847 → 1856 | 79.23 → 79.68 |
| `lib/screens/clock_dashboard_screen.dart` | 250 → 273 | 10.51 → 10.97 |
| `lib/services/geoapify_map_search_service.dart` | 152 → 152 | 6.01 → 6.01 |
| `lib/services/geoapify_poi_service.dart` | 179 → 179 | 7.90 → 7.90 |
| `lib/services/map_cycling_route_service.dart` | 543 → 543 | 23.40 → 23.40 |
| `lib/services/map_destination_search_service.dart` | 1289 → 1289 | 49.41 → 49.41 |
| `lib/services/map_weather_service.dart` | 853 → 853 | 28.01 → 28.01 |
| `lib/services/offline_map_service.dart` | 1359 → 1359 | 45.12 → 45.12 |
| `lib/services/route_explorer_service.dart` | 1436 → 1436 | 51.09 → 51.09 |
| `lib/services/update_news_catalog.dart` | 28 → 28 | 0.95 → 0.96 |
| `lib/widgets/map_navigation_3d_view.dart` | 1187 → 1187 | 38.03 → 38.03 |
| `pubspec.yaml` | 45 → 45 | 1.05 → 1.05 |
| `tool/android/launcher_home/LauncherActivity.kt` | 2795 → 2798 | 151.28 → 151.40 |
| `tool/android/launcher_home/LauncherClockDialog.kt` | 147 → 162 | 8.68 → 9.72 |
| `tool/android/launcher_home/LauncherEnergyDialog.kt` | 106 → 153 | 5.58 → 8.92 |
| `tool/android/launcher_home/LauncherHeaderIcons.kt` | 40 → 41 | 2.75 → 2.89 |
| `tool/android/launcher_home/LauncherSyncCenter.kt` | 708 → 713 | 50.21 → 50.77 |
| `tool/test_launcher_409.py` | 25 → 25 | 1.69 → 1.69 |
| `tool/test_launcher_clock_526.py` | 17 → 17 | 1.25 → 1.27 |
| `tool/test_launcher_dashboard_583.py` | 0 → 35 | 0.00 → 2.88 |
| `tool/version_baseline.json` | 6 → 6 | 0.21 → 0.23 |

Nenhum arquivo da base eliminado. Workflow e Gradle Android inalterados.

## Testes e pendências

- Base 1.0.581+581 confirmada no ZIP local e GitHub main; busca Drive nas duas contas não encontrou ZIP mais novo.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 612 testes aprovados, incluindo 6 novos; dois contratos anteriores foram atualizados para as substituições solicitadas dos botões antigos.
- `python3 -m unittest -q tool.test_update_automation_581 tool.test_github_updates_367 tool.test_github_updates_369 tool.test_github_updates_404`: 19 testes aprovados.
- `kotlinc` + `java -jar`: LauncherEnergyReadingTest (34 asserções) e LauncherWeatherPolicy (32 verificações) aprovados. Aviso de depreciação Java de Locale já existente. Não são testes de renderização Android.
- `tool/check_import_targets.py`, `tool/check_version_sync.py`, `tool/check_release_consistency.py`: aprovados.
- `timeout 18 bash tool/verify_project.sh`: saída 124 por limite local, sem falha de contrato exibida antes da interrupção. Verificador integral ainda pendente.
- Flutter/Dart, Android SDK e dispositivo indisponíveis: analyze, test, compilação APK e testes físicos pendentes.
- Espelhos Kotlin ativos e de bootstrap conferidos pelos testes. SDK 36, configuração de assinatura e workflow preservados.

## Roteiro de validação física

1. Abrir o relógio na HOME e na rota Flutter. Verificar atualização manual no ícone, estado ocupado, cache com data, ausência de cache, localização desativada, offline e retorno. O botão de Mapas foi retirado do cartão; o módulo próprio continua disponível e pode ser necessário para estabelecer o primeiro cache nativo.
2. Tocar em diferentes regiões dos cartões de bateria e AL Sistemas, retornar, repetir após reiniciar. Testar vínculo ausente, salvo, expirado e envio pendente. Confirmar que nenhuma ação de envio/monitoramento é disparada só por abrir os cartões.
3. Energia: comparar dados com Meu celular no mesmo intervalo. Testar leitura indisponível, carga completa, carga/descarga líquida, corrente zero, ausência de tensão e temperatura, atualização e economia de energia. Validar início/parada/retomada do monitoramento com autorização, bloqueio de notificação e teste ativo.
4. Verificar tema claro/escuro, fontes ampliadas, paisagem e telas estreitas, rolagem, foco de acessibilidade e retorno no Moto G60/API 31.
5. Revalidar abertura de atalhos (577), pastas (579) e download automático sob Doze (581). A correção física das falhas históricas não foi comprovada neste ambiente.


## Progresso de implementação

576–583: 8/8 etapas implementadas (100% do plano de código; não equivale a 100% de validação). A fase termina com esta entrega; não retomar a refatoração geral sem autorização.
