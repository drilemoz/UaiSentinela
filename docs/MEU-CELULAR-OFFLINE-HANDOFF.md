# Uai Sentinela — continuidade para refatoração (1.0.397+397)

## Objetivo
Refatorar sem acrescentar novas funcionalidades, usando o ZIP completo 1.0.397 como única base. Preservar comportamentos, identidade `alsistemas.uaisentinela`, SDK 36, assinatura permanente, atualizador e APKs release separados. Incrementar versão e build a cada entrega. Não iniciar sincronização online antes da conclusão do AL Sistemas.

## Inventário de maiores arquivos de código
Ordenado por tamanho em bytes; linhas físicas, inclusive vazias. `tool/android` é a fonte dos templates Android copiados pelo bootstrap; não refatorar somente a cópia em `android/`.

| Arquivo | Linhas | KiB |
|---|---:|---:|
| `lib/screens/map_monitoring_screen.dart` | 11,200 | 444.3 |
| `lib/screens/app_info_screen_components.dart` | 6,159 | 293.0 |
| `lib/screens/trip_planning_screen.dart` | 2,680 | 114.9 |
| `lib/widgets/offline_map_manager_sheet.dart` | 1,850 | 73.6 |
| `lib/controllers/monitor_controller.dart` | 1,800 | 67.4 |
| `lib/services/route_explorer_service.dart` | 1,436 | 51.1 |
| `lib/screens/monitor_screen.dart` | 1,346 | 50.9 |
| `lib/services/map_destination_search_service.dart` | 1,289 | 49.4 |
| `tool/android/MainActivity.kt` | 2,063 | 98.0 |
| `tool/android/native_transmitter/PhoneCameraBackgroundService.kt` | 1,205 | 62.7 |
| `tool/android/native_transmitter/PhoneCameraServer.kt` | 534 | 29.7 |
| `tool/android/AppDiagnostics.kt` | 325 | 18.3 |
| `tool/android/RadioPlaybackService.kt` | 457 | 16.1 |

## Documentação acumulada

| Arquivo | Linhas | KiB |
|---|---:|---:|
| `README.md` | 2,848 | 258.6 |
| `ARCHITECTURE.md` | 2,953 | 314.9 |
| `CHANGELOG.md` | 3,568 | 332.6 |

## Ordem recomendada
1. Criar inventário de responsabilidades, imports, testes e dependências; executar baseline de validação.
2. Separar documentação atual do histórico, mantendo notas de release e links; evitar duplicação de notas no Dart.
3. Extrair componentes, controllers e serviços da tela de mapas por responsabilidade, sem reescrever o mapa nem alterar contratos públicos.
4. Dividir `MainActivity.kt` por grupos de MethodChannel, mantendo templates e cópias nativas sincronizados.
5. Refatorar planejamento, gerenciador de mapas offline e controladores de monitoramento; validar a cada entrega.
6. Revisar Meu celular e a persistência de energia, garantir compatibilidade do protocolo LAN e testar aparelhos reais.

## Estado funcional e pendências
Consultar `RELEASE-1.0.395.md`, `RELEASE-1.0.396.md`, `RELEASE-1.0.397.md` e `VALIDATION-1.0.397.md`. O compartilhamento GPS é pontual e voluntário, sem rastreamento contínuo. A consulta remota depende da tela ativa. A integração online está adiada. Compilação Android e testes físicos ainda pendentes.
