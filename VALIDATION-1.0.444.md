# Validação — Uai Sentinela 1.0.444+444

Base: ZIP local 1.0.443+443. GitHub main retornou 1.0.440+440 e a busca nos dois Drives conectados não localizou o projeto. Nenhuma alteração remota nem exclusão de backups.

## Executado

- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 184 testes estáticos aprovados.
- `python3 -m unittest -q tool.test_github_updates_367 tool.test_github_updates_369 tool.test_github_updates_404 tool.test_startup_news_420`: 23 testes aprovados.
- Kotlin/JVM: compilação de LauncherBackupPolicy, LauncherClockPolicy, LauncherNamePolicy e LauncherGesturePolicy com LauncherBackup431Test: 20 verificações aprovadas. Não compila as Activities Android.
- `check_version_sync.py`, `check_release_consistency.py`, `check_latest_baseline.py`, `check_ci_contract.py`: aprovados.
- `timeout 15s bash tool/verify_project.sh`: exit 124, sem falhas exibidas até a interrupção. A suíte integral não foi concluída.
- Flutter/Dart e Android SDK não estão disponíveis. O novo teste `test/shared_backup_444_test.dart` foi incluído, mas não executado. Flutter Analyze, Flutter Test, build APK e teste físico pendentes.

## Teste físico recomendado (Android)

1. Criar um backup geral local e exportar para pasta escolhida no seletor Android. Conferir formato 2 e seções `profile`, `appearance`, `launcher`. Manter cópia privada; URLs e parâmetros de conexão e nomes dos apps podem conter dados sensíveis.
2. Mudar o tema, renomear um atalho, mover um app, ajustar relógio, alterar dock e uma regra de monitoramento. Restaurar o arquivo e voltar à HOME. Conferir os estados e a recriação única ao retomar. Confirmar que o widget externo existente e o papel de parede não foram substituídos.
3. Importar um backup antigo do launcher e conferir que só a organização HOME muda. Importar um backup geral antigo e conferir que só o perfil de monitoramento muda. O tema legado da HOME é inerte desde 443.
4. Testar arquivo inválido, seção ausente, chave fora da allowlist, excesso de tamanho, cancelamento no seletor e na confirmação. Nenhuma alteração deve ocorrer antes da validação dos blocos.
5. Simular falha de gravação: a HOME tenta recuperar as cinco seções anteriores; os outros motores não fazem parte de uma transação global. A falha deve ser sinalizada como potencial restauração parcial. Conferir também o perfil já em uso em uma tela de monitoramento ativa (sincronização runtime ainda não validada).

## Escopo e limitações

Não é backup de todas as bases do app. Exportação de eventos permanece independente; credenciais de APIs, userinfo RTSP, chave de acesso remoto, mídias, papel de parede e IDs de widgets externos não são copiados pelo novo backup. O perfil pode incluir URL, query e parâmetros de conexão; não compartilhar o JSON publicamente. A antiga interface HOME fica preservada no código, sem acesso pelo menu padrão. O formato 2 pode não ser entendido por versões anteriores do app. Restauração não é uma transação global, e a HOME só atualiza ao retornar/recriar. Nenhuma nova dependência, permissão ou mudança de CI.
