# Validação 1.0.516+516

- Base: ZIP local 1.0.515+515, confirmado em pubspec.yaml; GitHub main 515; pasta do Google Drive consultada, sem arquivos retornados. Nenhuma escrita remota.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 449 testes aprovados, incluindo cinco novos contratos estáticos. As contagens fixas históricas foram atualizadas para os dois novos destinos, sem remover os IDs anteriores.
- Kotlin/JVM: LauncherWidgetPolicyTest (63), LauncherModuleRequestTest (42), LauncherModule441Test (93), LauncherCatalog502Test (aprovado). Total de 198 verificações numeradas mais catálogo.
- check_release_consistency, check_version_sync, check_latest_baseline e check_startup_news_420 aprovados.
- `tool/verify_project.sh`: executado com limite de 15 s, saída 124 por tempo, sem falhas reportadas no trecho concluído. Não equivale à validação integral.
- Flutter, Dart e Android SDK não disponíveis localmente: `flutter analyze`, `flutter test`, compilação e testes reais de navegação/seleção de câmera permanecem pendentes. Testes Flutter de fábrica de rotas e identidade atualizados, não executados.
- Nenhuma consulta de mídia, câmera, rede ou histórico adicionada à HOME. Galeria aberta pelo launcher não conecta automaticamente; ao selecionar uma câmera cadastrada, usa o fluxo existente. Navegação interna mantém seu comportamento anterior. Estatísticas reutilizam EventHistoryService e StatisticsService, com tratamento de erro e nova tentativa de carregamento.
- SDK 36, identidade do aplicativo e workflow preservados. Espelhos Kotlin verificados pela suíte estática.
- ZIP completo: integridade e preservação dos arquivos da base verificadas na geração.
