# Validação 1.0.563+563

- Base local 561 confirmada pelo pubspec do ZIP; GitHub main 557; pasta Drive consultada sem ZIP mais recente. Nenhuma alteração remota.
- Etapa 562: extração da montagem da janela, insets, controles e barra de busca da HOME em componentes independentes. A Activity mantém os callbacks e o restante da composição.
- Etapa 563: extração do journal dos widgets externos; mantém o arquivo noBackupFilesDir, schema 4, leitura de schemas 2–4, migração anterior, proteção contra arquivo ilegível e AtomicFile. O host só atualiza estado em memória após gravação bem-sucedida. Sem novos recursos.
- 577 testes estáticos do launcher aprovados (3 novos). Os contratos anteriores foram atualizados para as novas localizações, sem remover verificações. Versionamento e consistência de release aprovados.
- Verificação integral interrompida por timeout de 25 segundos (código 124), sem falhas registradas até a interrupção. Flutter/Android SDK indisponíveis: analyze, flutter test, compilação e validação física pendentes. Não foram executados novos testes Kotlin instrumentados.
- A redução dos arquivos não comprova redução de memória nem aumento de desempenho; a refatoração da construção restante da interface e do host de widgets continua pendente.

## Medidas (linhas e bytes, antes → depois)
- LauncherActivity.kt: 3155 → 3078; 176467 → 171588 bytes.
- LauncherExternalWidget.kt: 739 → 700; 46077 → 43500 bytes.
- LauncherWindowLayout.kt: 0 → 70; 0 → 4052 bytes.
- LauncherHomeSearchBar.kt: 0 → 54; 0 → 2918 bytes.
- LauncherExternalWidgetJournal.kt: 0 → 57; 0 → 3213 bytes.
- 101 componentes Kotlin espelhados.
