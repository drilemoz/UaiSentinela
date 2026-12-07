# Validação 1.0.427+427

Base: ZIP local 1.0.426+426 (pubspec inspecionado), GitHub main 1.0.425+425. Drive indisponível por conta vinculada não elegível; sem upload ou exclusão remota.

- 102 testes estáticos do launcher aprovados (`python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`), incluindo cinco novos contratos de arraste para pastas, seletores e espelhamento.
- 20 testes de inicialização, atualização GitHub e sincronização de versão aprovados.
- 14 verificações executáveis Kotlin/JVM da cópia entre áreas aprovadas (`LauncherCrossArea427Test.kt` com `LauncherFolderPolicy`, `LauncherCellPolicy` e `LauncherOrder`): preservação de origem, duplicatas, limites e células ocupadas.
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`, `check_ci_contract.py`, `check_import_targets.py`, `check_news_catalog_policy.py` e `bash -n tool/bootstrap_android.sh` aprovados.
- `timeout 18s bash tool/verify_project.sh`: exit 124; testes executados até a interrupção sem falha reportada; verificação integral não concluída.
- Flutter/Dart e SDK Android indisponíveis localmente: analyze, test, compilação e entrega real dos eventos de arraste pendentes.

Teste manual: no modo Organizar, arrastar atalhos da grade e do dock para pasta existente e + Pasta; salvar e cancelar criação; verificar a origem, capacidade, duplicatas, cancelamento do arraste e recuperação do destaque; confirmar seletores diretos, reiniciar e conferir persistência; testar rotação e troca de página. Pastas ficam na faixa compartilhada, não nas células; soltar sobre outro ícone troca posições. O arraste direto da gaveta e a criação de pasta sobrepondo ícones ainda não foram implementados. Nenhuma mudança na seleção HOME.
