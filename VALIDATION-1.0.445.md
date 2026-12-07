# Validação — 1.0.445+445

Base: ZIP local 1.0.444+444, conferido em pubspec.yaml. GitHub main retornou 1.0.440+440; duas buscas no Drive não localizaram a pasta. Nenhum upload, exclusão ou commit remoto realizado.

## Executado

- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 189 testes aprovados.
- `python3 -m unittest -q tool/test_meu_celular_39*.py tool/test_battery_estimate_401.py tool/test_github_updates_367.py tool/test_github_updates_369.py tool/test_github_updates_404.py`: 53 testes aprovados.
- `kotlinc tool/android/meucelular/RecentTelemetry.kt tool/kotlin_tests/RecentTelemetry445Test.kt -include-runtime -d /tmp/telemetry445.jar && java -jar /tmp/telemetry445.jar`: 1.013 verificações JVM da política pura; inclui expiração, atualização forçada, regressão de relógio, falhas e concorrência. Não é teste de Android.
- check_version_sync, check_release_consistency, check_latest_baseline, check_ci_contract: aprovados.
- `timeout 15s bash tool/verify_project.sh`: código 124, interrompido por tempo, sem falhas reportadas até a interrupção. Validação integral não concluída.

## Pendente no workflow e aparelho

Flutter/SDK Android indisponíveis no ambiente: Flutter Analyze, Flutter Test e APK não executados. Confirmar compilação SDK 36 pelo workflow existente. No Moto G60, comparar HOME/Meu celular/Saúde do sistema, alternar carregador conectado/desconectado e testar atualização manual, conferir corrente/temperatura/horários, RAM disponível (não confundir com PSS), histórico e alertas. Verificar execução em segundo plano e consumo real de bateria. O compartilhamento de bateria e testes usam leitura fresca; cache da interface não deve inserir leituras antigas no histórico. Em Saúde do sistema, leituras de RAM ou volume indisponíveis devem aparecer como indisponíveis. A câmera transmissora mantém leitor específico, e dados de CPU/PSS não são compartilhados pelo cache de recursos. Sem estimativa de economia energética sem medição.
