# Relatório técnico — Uai Sentinela 1.0.593+593

Data: 09/12/2026. Base: 1.0.591+591. SHA-256 conferido: 675d9cf690667f3bc18d694fa83ec154d31fc49f721c0dc1bd6100811322c065. GitHub main confirmou pubspec 591; a pasta Uai Sentinela encontrada no Drive não retornou arquivos; segunda conta sem resultados. Não foi feita publicação nem exclusão remota.

## Build 91
O analisador Flutter apontou seis erros de sintaxe nas linhas 273–274 e aviso de código morto em clock_dashboard_screen.dart. Removido parêntese excedente no fechamento da lista/Scaffold. A confirmação por Flutter analyze no CI permanece pendente. Nenhuma regra de lint foi desativada.

## Etapa 592 — APIs, armazenamento e backup
Cabeçalhos compartilhados, cartões, ações adaptáveis, agrupamento, estados de carregamento/erro e confirmação de limpeza. Preservados fluxo de configuração inicial, revelação explícita de chaves, armazenamento seguro, importação/exportação .env autorizada, seleção de backup e restauração. Sem alterar formatos, endpoints ou credenciais. Ações Google reorganizadas em Wrap, rótulo Verificar configuração mantido.

## Etapa 593 — diagnóstico, histórico, galeria e estatísticas
Cabeçalho fixo compartilhado, rolagem dos painéis, filtros adaptáveis/recolhíveis, estados de erro com nova tentativa e métricas responsivas. Preservados eventos, cálculos e exportações. Alertas/clipes também ajustados. Mapas e câmeras em tela cheia não foram reformulados nesta entrega. Ações nativas de permissão permanecem do sistema.

## Estabilidade e escopo
Nenhuma fonte Kotlin alterada; LauncherActivity permanece com 2826 linhas e 156950 bytes. Mantidos os espelhos nativos e as correções de hit-test da 591. O comportamento físico nas extremidades da grade ainda exige teste no Moto G60; não é possível declarar o defeito definitivamente resolvido. Serviços de mapas receberam apenas atualização de identificação de versão, não de algoritmo. Versão pública/build 593; workflow APK preservado. Testes de layout atualizados para verificar os novos componentes, mantendo verificações de callbacks e lint.

## Validação
# Validação Uai Sentinela 1.0.593+593

- 632 contratos estáticos do launcher: aprovados.
- 590 verificações Kotlin/JVM com dublês: aprovadas; não equivalem a teste físico.
- 19 testes de atualização e 5 regressões novas: aprovados.
- 13 testes de APIs: aprovados após preservar o rótulo Verificar configuração.
- 93 testes relacionados aos módulos modificados: aprovados com PYTHONPATH=tool (grupos podem se sobrepor).
- Checagens de versão, release, baseline, CI e imports: aprovadas.
- verify_project.sh: Não concluído no momento do empacotamento; aprovação integral não demonstrada.
- Flutter analyze, Flutter test e APK: não executados, SDKs indisponíveis no ambiente.
- Moto G60: testes físicos de toque, aparência, acessibilidade e fluxos de dados pendentes.

Últimas linhas da verificação geral na hora do fechamento:
```
OK
----------------------------------------------------------------------
Ran 5 tests in 0.001s

OK
IA 258: controles, automação, relatório, fallback, transmissor OK
----------------------------------------------------------------------
Ran 5 tests in 0.004s

OK
----------------------------------------------------------------------
Ran 3 tests in 0.002s

OK
----------------------------------------------------------------------
Ran 5 tests in 0.004s

OK
```

## Inventário de alterações
| Arquivo | Linhas antes → depois | Bytes antes → depois |
|---|---:|---:|
| `ARCHITECTURE.md` | 4363 → 4371 | 436607 → 437095 |
| `CHANGELOG.md` | 4957 → 4965 | 447494 → 447982 |
| `README.md` | 4301 → 4309 | 372756 → 373244 |
| `VALIDATION.md` | 9 → 17 | 326 → 814 |
| `app_identity.json` | 10 → 10 | 352 → 352 |
| `github-manager.json` | 16 → 16 | 354 → 354 |
| `lib/core/app_metadata.dart` | 9 → 9 | 278 → 278 |
| `lib/screens/alerts_clips_screen.dart` | 464 → 468 | 16399 → 16613 |
| `lib/screens/api_service_help.dart` | 202 → 204 | 9583 → 9647 |
| `lib/screens/api_services_setup_screen.dart` | 490 → 489 | 21429 → 21162 |
| `lib/screens/app_info_history_panels.dart` | 1000 → 1002 | 15468 → 15498 |
| `lib/screens/app_info_screen_components.dart` | 1905 → 1915 | 84137 → 84651 |
| `lib/screens/clock_dashboard_screen.dart` | 276 → 276 | 11375 → 11374 |
| `lib/screens/data_usage_screen.dart` | 453 → 449 | 15652 → 15777 |
| `lib/screens/error_center_screen.dart` | 371 → 380 | 12726 → 13610 |
| `lib/screens/error_center_screen_components.dart` | 515 → 532 | 17057 → 17898 |
| `lib/screens/events_screen.dart` | 399 → 365 | 14028 → 13431 |
| `lib/screens/events_screen_components.dart` | 283 → 283 | 8927 → 9004 |
| `lib/screens/gemini_map_settings_screen.dart` | 207 → 210 | 8843 → 8926 |
| `lib/screens/google_maps_key_screen.dart` | 337 → 296 | 13406 → 11965 |
| `lib/screens/partner_api_key_screen.dart` | 201 → 204 | 7999 → 8070 |
| `lib/screens/registered_api_keys_screen.dart` | 216 → 218 | 7983 → 8039 |
| `lib/screens/remote_gallery_screen.dart` | 552 → 559 | 22561 → 23018 |
| `lib/screens/statistics_screen.dart` | 131 → 141 | 5898 → 6432 |
| `lib/screens/storage_backup_screen.dart` | 237 → 279 | 11495 → 13445 |
| `lib/screens/system_health_screen.dart` | 404 → 408 | 15586 → 15801 |
| `lib/screens/system_health_screen_components.dart` | 138 → 121 | 4015 → 3584 |
| `lib/services/geoapify_map_search_service.dart` | 152 → 152 | 6152 → 6152 |
| `lib/services/geoapify_poi_service.dart` | 179 → 179 | 8092 → 8092 |
| `lib/services/map_cycling_route_service.dart` | 543 → 543 | 23958 → 23958 |
| `lib/services/map_destination_search_service.dart` | 1289 → 1289 | 50600 → 50600 |
| `lib/services/map_weather_service.dart` | 853 → 853 | 28682 → 28682 |
| `lib/services/offline_map_service.dart` | 1359 → 1359 | 46206 → 46206 |
| `lib/services/route_explorer_service.dart` | 1436 → 1436 | 52321 → 52321 |
| `lib/services/update_news_catalog.dart` | 29 → 29 | 1066 → 1036 |
| `lib/widgets/map_navigation_3d_view.dart` | 1187 → 1187 | 38944 → 38944 |
| `lib/widgets/offline_map_manager_sheet.dart` | 1700 → 1700 | 71095 → 71082 |
| `lib/widgets/uaisentinela_ui.dart` | 403 → 405 | 12772 → 12862 |
| `pubspec.yaml` | 45 → 45 | 1074 → 1074 |
| `tool/test_api_plaintext_352.py` | 49 → 51 | 2763 → 2915 |
| `tool/verify_project.sh` | 3509 → 3510 | 280226 → 280302 |
| `tool/version_baseline.json` | 6 → 6 | 221 → 254 |

Novos arquivos: RELEASE-1.0.593.md, VALIDATION-1.0.593.md, RELATORIO-1.0.593.md e tool/test_visual_modules_593.py.

## Fila
8 de 10 etapas implementadas (80% de implementação, não de validação). Próxima entrega prevista 1.0.595+595: etapas 594–595 (mapas, viagens, câmeras, monitoramento e revisão final). Antes de avançar, verificar novos logs e priorizar regressões conhecidas.
