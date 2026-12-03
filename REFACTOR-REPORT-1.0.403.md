# Refatoração 1.0.403+403

Base exclusiva: ZIP 1.0.402+402.

- Separados os componentes de clima, etapas e preparação offline do planejamento e os widgets de localização do mapa.
- Resultados assíncronos antigos não sobrescrevem edições recentes da viagem.
- Contratos de regressão e documentação atualizados, sem novas funcionalidades.

As extensões privadas mantêm os corpos originais e não movimentam setState ou ciclos de vida. A guarda por identidade do rascunho imutável invalida respostas após qualquer edição, mesmo se o ID permanecer igual; uma nova consulta manual poderá ser necessária. Não modifica o armazenamento nem o contrato de rede.

| Arquivo | Linhas antes | Linhas depois |
|---|---:|---:|
| `trip_planning_screen.dart` | 2451 | 2052 |
| `map_monitoring_screen.dart` | 7440 | 7301 |
| `trip_planning_weather_widgets.dart` | — | 51 |
| `trip_planning_stage_navigation.dart` | — | 106 |
| `trip_planning_day_widgets.dart` | — | 178 |
| `trip_planning_offline_widgets.dart` | — | 74 |
| `map_monitoring_screen_location_widgets.dart` | — | 145 |

O contrato histórico 361 foi adaptado à guarda mais abrangente. Foram preservados os demais contratos, o histórico e todos os arquivos originais. Consulte `VALIDATION-1.0.403.md` para limitações.
