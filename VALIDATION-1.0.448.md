# Validação — 1.0.448+448

## Build 31

Log fornecido: `UaiSentinela-Android-APK-31-logs.zip`, etapa `build/12_Analise estatica.txt`, 07/12/2026 15:34 UTC. `flutter analyze --fatal-infos --fatal-warnings` reportou uma ocorrência de `unnecessary_underscores` em `lib/services/appearance_settings_service.dart:130:77`; saída 1. A correção substitui `StackTrace __` por `StackTrace _`. Não foram relaxados os gates de CI. A compilação não chegou à etapa APK nesse log.

## Executado localmente

- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 202 testes aprovados.
- `kotlinc tool/android/launcher_home/LauncherSyncPolicy.kt tool/kotlin_tests/LauncherSync448Test.kt -include-runtime -d /tmp/uai448-sync.jar && java -jar /tmp/uai448-sync.jar`: 29 verificações aprovadas.
- `python3 -m unittest tool.test_github_updates_367 tool.test_github_updates_369 tool.test_github_updates_404 tool.test_startup_news_420 -q`: 23 testes aprovados.
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`, `check_ci_contract.py`, `check_import_targets.py`: aprovados.
- `timeout 15s bash tool/verify_project.sh`: código 124, limite de execução atingido; sem falhas reportadas antes da interrupção.

## Pendente

Flutter, Dart e Android SDK não disponíveis no ambiente; `flutter analyze`, `flutter test` e compilação APK não executados. Testes estáticos não substituem testes de interface Android. Testar abertura do painel nas duas interfaces, manutenção do ID, salvar/remover endereço e rejeição de URL inválida. Validar a API real do servidor antes de qualquer sincronização; nenhuma comunicação foi implementada. Monitoramento de bateria da versão 447 ainda requer teste em aparelho. Base local 447, GitHub 446, buscas no Drive vazias; nenhuma publicação ou exclusão remota.
