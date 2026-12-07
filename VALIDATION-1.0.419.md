# Validação 1.0.419+419

Base local confirmada: ZIP 1.0.418+418, maior versão dos ZIPs locais por pubspec. GitHub main também 1.0.418+418; busca Drive sem resultados. Não houve publicação ou alteração remota.

- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`: aprovados.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 66 testes aprovados.
- `python3 -m unittest -q tool.test_github_updates_367 tool.test_version_guard_353 tool.test_meu_celular_391`: 11 testes aprovados.
- `kotlinc` e `LauncherExternalWidgetPolicyTest.kt`: 25 verificações executáveis aprovadas (estados válidos, transições, callbacks, limites e IDs órfãos).
- `timeout 20s bash tool/verify_project.sh`: saída 124, limite local; metadados e testes iniciais aprovados, não concluído.
- SDK compile/target 36, min 29, dependências e workflow preservados. Manifest e fontes Kotlin espelhados. Nenhuma dependência nova; declaração BIND_APPWIDGET para o fluxo autorizado pelo sistema.
- Todos os arquivos da base preservados. ZIP conferido por CRC e comparação de nomes.

Pendências: Flutter analyze/test, compilação Android e validação real da autorização, configuração, cancelamento, renderização RemoteViews, rotação, processo recriado durante configuração, remoção do provedor e ajuste de tamanho em aparelhos. O host limita-se a um widget externo do perfil atual; 120–300 dp de altura, sem arraste, posicionamento livre ou perfis adicionais. Não foram medidos RAM e desempenho. A API pode variar conforme o fabricante. Não há APK nesta entrega.
