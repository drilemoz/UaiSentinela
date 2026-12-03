# Validação — Uai Sentinela 1.0.406+406

Base: UaiSentinela-v1.0.405-source.zip anexado, pubspec 1.0.405+405, ZIP íntegro. Busca pelo projeto no Drive não retornou arquivos; não foi confirmada uma versão remota mais recente. Nenhum arquivo original eliminado.

## Concluído
- 15 testes estáticos direcionados (launcher 405/406, atualizador 404 e guarda de versão): aprovados.
- Metadados de versão, catálogo de novidades, destinos de imports Dart, contrato do CI e sintaxe do bootstrap: aprovados.
- Espelhos Kotlin e manifesto conferidos. Workflow, assinatura, SDK 36 e seleção de ABI sem alterações.
- Verificador preventivo integral executado com limite de 20 segundos: não concluído (timeout 124); as etapas concluídas até esse ponto passaram.

## Pendente
- SDK Flutter e Android indisponíveis no ambiente: flutter analyze, flutter test, compilação Gradle e testes físicos pendentes.
- Validar HOME padrão, retorno via gesto/botão, teclado, rotação, persistência dos favoritos após reinício, abrir apps, toque prolongado, modo claro/escuro e retorno ao launcher original.
- Não houve medição de RAM ou desempenho. Widgets, reordenação de favoritos, perfis de trabalho e demais migrações nativas permanecem pendentes. Não foi publicado no GitHub nem enviado ao Drive.
