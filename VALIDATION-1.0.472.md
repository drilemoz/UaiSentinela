# Validação 1.0.472+472

- Base exclusiva: UaiSentinela-v1.0.471-source.zip, pubspec 1.0.471+471. Sem acesso ao Drive, GitHub ou VPS, conforme escopo explícito.
- 291 testes estáticos de launcher aprovados (4 novos); três contratos anteriores ajustados para três escopos e 24 rotas, com verificação de cobertura e exclusividade dos campos.
- 15 verificações executadas em Kotlin/JVM de restauração isolada, idempotência e ordem de restauração, com classe real de aparência e stub temporário de android.content (não testa Android UI nem armazenamento real).
- check_release_consistency.py e check_version_sync.py aprovados; verify_project.sh executado por 25 s, saída 124 (tempo limite), etapas concluídas sem erros.
- Flutter, Dart e Android SDK indisponíveis. APK, Flutter analyze, Flutter test e teste em aparelho não executados.
- 1.937 arquivos da base mantidos: 1.906 idênticos, 31 modificados, 3 adicionados; nenhum excluído. Workflow, Gradle, integração AL Sistemas, persistência e backup preservados. SDK 36 e dependências inalterados.
- A gaveta passa a ter sete seletores já suportados pelo motor. Modo lista desabilita linhas e colunas sem apagar os valores. Pesquisa e índice A–Z existentes são explicados, não foi criado novo motor nem nova configuração de pesquisa. A engrenagem é exibida apenas na gaveta. O dock e pacote de ícones continuam compartilhando o editor restante.
- Pendências: confirmar compilação e navegação no aparelho, testar alternância dos modos, preservação do estado em recreate(), temas e restauração. Progresso estimado: 38% de implementação, não homologação. Próxima etapa: ícones e aparência.
