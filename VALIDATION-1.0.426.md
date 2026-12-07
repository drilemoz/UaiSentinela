# Validação 1.0.426+426

Base: ZIP local 1.0.425+425 (pubspec inspecionado), GitHub main 1.0.424+424. Drive indisponível por conta vinculada não elegível; sem upload ou exclusão remota.

- 97 testes estáticos do launcher aprovados (`python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`). Contrato antigo 421 atualizado para verificar a nova gravação conjunta de células e lista legada, preservando o commit único nas transferências.
- 20 testes de inicialização, atualização GitHub e sincronização de versão aprovados.
- 18 verificações executáveis Kotlin/JVM da política de células aprovadas (migração, troca, lacunas, limites, rejeição de sobreposição por novo item, recuperação de dados inválidos e imutabilidade).
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`, `check_ci_contract.py`, `check_import_targets.py` e `bash -n tool/bootstrap_android.sh` aprovados.
- `timeout 18s bash tool/verify_project.sh`: exit 124, etapas executadas sem falhas reportadas; verificação integral não concluída.
- Flutter/Dart e SDK Android indisponíveis localmente: analyze, test, compilação e comportamento real do GridView pendentes.

Teste manual necessário: atualizar uma instalação com favoritos, organizar em posições vazias, trocar ícones, sair do modo Organizar, reiniciar, verificar persistência, copiar do dock sem substituir outro ícone, transferir entre páginas, remover favorito sem compactar, alternar gaveta/painel, alterar colunas e rotação, testar com rótulos desligados e aplicativo removido. O posicionamento é por índice lógico de 24 células, não por coordenadas de pixels; a grade pode rolar verticalmente. Não há arraste direto da gaveta nem arraste entre páginas nesta versão. Não foi alterada a seleção HOME.
