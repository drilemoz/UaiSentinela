# Validação 1.0.470+470

- Base local exclusiva: UaiSentinela-v1.0.469-source.zip, metadados conferidos. Drive/GitHub não consultados por instrução de usar somente o anexo; nenhuma alteração remota.
- 282 testes estáticos do launcher aprovados (277 anteriores + 5 novos).
- 12 casos de pesquisa executados com kotlinc/JVM, reutilizando LauncherDrawerPolicy; todos aprovados.
- Verificadores de versão, consistência de release e catálogo de novidades aprovados. Corrigida a referência de versão em VALIDATION.md detectada na primeira verificação.
- `tool/verify_project.sh` iniciado; execução interrompida por limite do ambiente, sem falhas observadas nas etapas concluídas. Não declarar aprovação integral.
- Flutter, Dart e Android SDK indisponíveis: não executados flutter analyze, flutter test nem compilação do APK. Kotlin/JVM testa somente as regras puras de pesquisa, não as Views Android.
- Conferência de espelhamento dos fontes Kotlin, SDK 36, workflow, dependências e arquivos de sincronização; nenhuma alteração de permissões ou preferências.
- Homologação em aparelho: verificar modo claro/escuro, cores, teclado em retrato e paisagem, fontes ampliadas, TalkBack, pesquisa e retorno entre categorias, 22 rotas, atualização sobre versão instalada e acesso ao AL Sistemas. Não houve teste na VPS.
- Prévia apresentada como esquema, não captura real.
