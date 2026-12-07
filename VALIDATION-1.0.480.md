# Validação Uai Sentinela 1.0.480+480

Base exclusiva: ZIP local 1.0.479, pubspec conferido. AGENTS, README, ARCHITECTURE, CHANGELOG, notas e validação da versão anterior consultados. Sem consulta remota, sem alterações de servidor.

## Implementação
- Resultado de pesquisa memorizado por identidade do índice e texto normalizado. Troca de página usa subList; alteração de nome/catálogo invalida o resultado. Mantém a pesquisa por nome/pacote, ordem, modos e geometria adaptativa.
- O cache de bitmaps conserva até 25% do orçamento (256 KiB a 1 MiB) ao parar a Activity, cancela fila e callbacks e invalida tickets antigos. UI_HIDDEN reduz até 256 KiB; pressão crítica de execução e BACKGROUND descartam entradas. Tarefas em execução não são garantia de ausência de novas entradas sob pressão; orçamento permanece reduzido. Destruição e mudanças de pacote invalidam todo o cache. O orçamento não representa a RAM total do processo. Tamanho de raster inclui o dock configurado para preservar qualidade.
- Mudança de modo não notifica a grade duas vezes na mesma passagem; alterações posteriores de geometria ainda notificam. Consulta de defaults do dock só acontece se a preferência ainda não existe (inclusive preserva dock explicitamente vazio).
- Não foram alterados serviço, protocolo, permissões ou sincronização AL Sistemas; sem novas dependências. Nenhuma promessa de execução permanente pelo Android.

## Verificações efetivas
- 326 testes estáticos do launcher aprovados (4 novos). Um contrato de paginação antigo atualizado para o novo método de fatiamento; comportamento comparado em Kotlin/JVM.
- 859 verificações Kotlin/JVM aprovadas: equivalência de páginas em catálogo de 102 itens, reutilização de resultado, invalidação, pressão e orçamento de memória.
- Versionamento, consistência, catálogo de novidades e contrato de inicialização aprovados.
- Verificador integral interrompido por limite de 25 segundos (código 124); 13 grupos com OK, nenhuma falha registrada até a interrupção.
- Flutter/Dart e Android SDK indisponíveis: analyze, testes Flutter, compilação do APK, testes de interface, estabilidade em aparelho e medição de RAM/latência continuam pendentes.
- Próxima etapa: revisão geral, incluindo ciclo de vida, retomada da HOME, 7/8 fileiras, rotação, pressão de memória e regressões. Estimativa de implementação 96%, não homologação.
