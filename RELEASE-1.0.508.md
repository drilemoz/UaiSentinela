# Uai Sentinela 1.0.508+508

## 1.0.508+508 — Energia compartilhada na HOME

- Widget opcional Energia e autonomia na HOME, inclusive no modo desktop.
- Painel rápido, widget e resumo compartilham uma leitura real e o ciclo de atualização de 15 segundos.
- Diagnóstico da origem da corrente e acesso ao painel sem criar outro serviço ou histórico.

[Notas](RELEASE-1.0.508.md) · [Validação](VALIDATION-1.0.508.md)

## Arquitetura

O widget Energia é opt-in em Widgets e atalhos. Usa LauncherEnergyReading alimentado pela única amostra de BatteryReader em refreshTelemetry. A demanda de energia participa do agendamento existente; o widget não possui leitura, timer ou serviço próprios. Ao tocar abre o painel nativo, que reutiliza BatteryWatchService e o acesso Meu celular. Potência líquida não representa produção solar. Dados ausentes não são estimados.

Base ZIP 507; GitHub main 505; pasta Drive consultada sem arquivos.
