# Validação — Uai Sentinela 1.0.411+411

Base: código-fonte 1.0.410+410, conferido no ZIP local. A busca no Drive não retornou arquivos.

## Build Android APK 14

O passo Verificação preventiva terminou com `ERRO DE VERSAO: github-manager.json: versão Android divergente`. O ZIP 410 tinha `android.versionCode` igual a 409. A build não chegou à compilação Android.

## Executado localmente

- `python3 tool/check_release_consistency.py`: aprovado.
- `python3 tool/check_version_sync.py`: aprovado.
- `python3 tool/check_latest_baseline.py`: aprovado.
- 34 testes Python direcionados (metadados, regressão de versionamento e launcher 405–410): aprovados.
- `kotlinc` + `java -jar` para `LauncherUpdatePolicyTest.kt`: 21 verificações aprovadas.
- `bash -n tool/verify_project.sh`: aprovado.
- Workflow original preservado; compileSdk e targetSdk 36.

## Pendente

- Verificação integral `tool/verify_project.sh`: executada por 160 s; excedeu o limite local (124), após superar o ponto da falha da build 14 e os contratos do buildfix #185. Nenhuma outra falha observada nesse intervalo; validação integral pendente.
- Flutter analyze, Flutter test, compilação APK e testes em dispositivo: SDKs Flutter/Android indisponíveis neste ambiente.
- A otimização de memória e inicialização planejada fica para a próxima entrega, sem misturar mudanças funcionais nesta correção.
