# Refatoração 1.0.402+402

Base exclusiva: `UaiSentinela-v1.0.401-source.zip`, conferida no `pubspec.yaml`. Nenhuma fonte remota consultada, conforme a etapa de continuidade local.

## Separação por responsabilidade

| Arquivo | Linhas antes | Linhas depois |
|---|---:|---:|
| `lib/screens/map_monitoring_screen.dart` | 7646 | 7440 |
| `lib/widgets/offline_map_manager_sheet.dart` | 1850 | 1700 |
| `lib/screens/map_monitoring_screen_poi_widgets.dart` | — | 66 |
| `lib/screens/map_monitoring_screen_appearance_widgets.dart` | — | 91 |
| `lib/screens/map_monitoring_screen_camera_sources_widgets.dart` | — | 66 |
| `lib/widgets/offline_map_manager_planning.dart` | — | 156 |

Cada bloco extraído foi comparado com o texto original do ZIP 401, sem diferença no corpo. Extensões privadas em `part` mantêm a biblioteca e os campos de estado originais. Não foram movidos ciclos de vida ou chamadas protegidas a `setState`.

## Correções preventivas

- `BatteryCounterMeanTracker`: limpar média e janela antigas quando o cálculo atual não é válido, inclusive para leituras duplicadas que antes podiam recuperar uma média obsoleta. Duplicatas de uma janela ainda válida continuam preservando o resultado.
- `BatterySnapshot.sampledAt`: rejeitar epoch negativo, fracionário, não finito ou além do intervalo de `DateTime`, sem lançar exceção durante a renderização.
- Testes de regressão nativos e Flutter adicionados. O teste Flutter requer SDK para execução.

## Preservação

Workflow, Gradle, bootstrap Android, assinatura, atualizador e recursos do ícone permanecem idênticos ao ZIP 401. Os arquivos anteriores de documentação permanecem disponíveis. Não há integração online nova. A validação de runtime e de hardware permanece pendente.
