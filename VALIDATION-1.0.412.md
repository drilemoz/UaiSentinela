# Validação — Uai Sentinela 1.0.412+412

Base: ZIP local 1.0.411+411, pubspec conferido. Busca no Google Drive não retornou arquivos do projeto. Nenhum upload remoto efetuado.

- 43 testes direcionados aprovados (launcher 405–412, atualizador 367/404 e sincronização de versão 270).
- `check_release_consistency.py`, `check_version_sync.py`, `check_ci_contract.py`, `check_import_targets.py` e `bash -n tool/bootstrap_android.sh`: aprovados.
- `tool/verify_project.sh`: executado, interrompido por limite local de 15 segundos (código 124); sem falhas nos passos concluídos.
- Flutter/Android SDK indisponíveis: compilação Android, flutter analyze, flutter test e testes em dispositivo ainda pendentes.
- Cache LRU de 4 MiB é apenas o limite de bitmaps retidos pelo cache, não a memória total da Activity. Fila de 128 solicitações; em saturação, ícones antigos podem permanecer genéricos até nova vinculação. Não há medição de RAM ou tempo de inicialização em aparelho.
- Testar retorno à HOME, instalação/remoção/atualização de app, rolagem rápida, busca, troca de tema e pressão de memória; confirmar atualização de ícones, favoritos, dock e central de atualização.
