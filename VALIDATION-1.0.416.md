# Validação — Uai Sentinela 1.0.416+416

Base real: ZIP local 1.0.415+415; pubspec de todos os ZIPs locais 405–415 conferido. GitHub `drilemoz/UaiSentinela`, branch `main`, retornou pubspec 1.0.413+413 (blob d594ebf3b01b0bcee631ace7a9eb6a636f769aa0). A busca no Drive não retornou a pasta do projeto; não houve upload, alteração remota nem exclusão de versões.

- 52 testes estáticos do launcher, 29 de atualização, notícias, versão e isolamento, e 2 de diagnóstico/bootstrap: 83 testes direcionados aprovados.
- 26 verificações executáveis Kotlin/JVM da política de módulos e compatibilidade dos atalhos: aprovadas. Testam lista permitida, consumo único, pedido mais recente, expiração, cancelamento, deduplicação, limite e serialização.
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`, `check_news_catalog_policy.py`, `check_import_targets.py`, `check_ci_contract.py` e checagem sintática do bootstrap e verificador integral aprovados.
- `tool/verify_project.sh` executado com limite local de 35 segundos: encerrou com código 124 após avançar por vários grupos, sem falha exibida até a interrupção. Não equivale a validação integral.
- Flutter e SDK Android ausentes. `flutter analyze`, `flutter test`, build Android e teste de integração em aparelho pendentes; teste Dart `test/launcher_module_routes_test.dart` incluído, ainda não executado.

## Testes manuais necessários
- Cold start e warm start a partir do menu e dos atalhos; cada módulo deve abrir uma vez, Voltar deve preservar a navegação existente quando o próprio módulo não alterar a pilha.
- Verificar configuração inicial incompleta, seleção de modo, monitor e transmissão exclusiva: não abrir atalhos Flutter nesses estados. Repetir após mudar ao modo normal. Energia e atualizações nativas não foram alteradas.
- Testar retorno à HOME, rotação, atualização do aplicativo e interrupção da abertura. A caixa de pedidos não sobrevive à morte do processo, expira após 120 segundos e o pedido pode ser descartado se a Activity sair do primeiro plano durante a conferência. Sem dados ou rotas arbitrárias recebidos via Intent.
- Verificar as permissões e os comportamentos já existentes em cada tela, inclusive mapas e câmeras. Não foram migradas para Kotlin as sete telas Flutter completas; sem novas permissões/dependências e sem novo serviço de fundo. O limite de quatro atalhos é compartilhado entre as opções antigas e novas.
