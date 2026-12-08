# Validação Uai Sentinela 1.0.488+488

Base exclusiva ZIP local 1.0.487+487, conferido no pubspec; AGENTS, README, CHANGELOG, ARCHITECTURE, release e validação anteriores consultados. Sem consulta remota por escopo.

## Implementação
- Estado local schema 3, leitor legado e schema 2 mantidos: página compartilhada (-1), largura solicitada 100%, alinhamento central. IDs, altura e ordem anteriores preservados. Novas instâncias iniciam na página atual. O armazenamento continua local e atômico; não exporta IDs.
- Página numérica ou todas, largura solicitada de 25–100% e alinhamento esquerdo/centro/direito. A largura efetiva é limitada pela área medida e dimensões de resize do provedor. Sem suporte horizontal, conserva largura integral e desabilita o ajuste. Alterações persistidas somente ao salvar. Altura e ordem continuam independentes.
- Visibilidade atualizada ao mudar de página sem reconstruir host views; gaveta continua ocultando o conjunto. Se o número da página exceder a contagem, exibe na última disponível; ao reordenar páginas, widget permanece associado ao número, não à identidade dos atalhos. Não altera os atalhos, não ocupa células, não implementa arraste livre ou encaixe lado a lado; lista vertical rolável permanece.
- Um contrato estático anterior adaptado para exigir schema 3 e aceitação de schema 2. Sem alterações em permissões, integração, SDK, dependências ou workflow.

## Testes efetivos
- 351 testes estáticos do launcher (3 novos), 5.231 verificações Kotlin/JVM de largura, visibilidade e persistência lógica, 1.705 da coleção, 25 da política de vínculo e 19 da altura. Nove testes de inicialização aprovados; versionamento, consistência, baseline e novidades aprovados.
- Verificador integral: timeout 18 s, 10 grupos unittest aprovados, sem falha registrada até interrupção.
- Flutter, Dart e Android SDK indisponíveis: analyze, flutter test, compilação, eventos físicos e medidas reais pendentes.

## Homologação necessária
Atualizar sobre schema 2 com widgets ativos e vínculo pendente; testar largura em diferentes orientações e densidades, provedores de tamanho fixo, mínimos e máximos, mudar página e reordenar/excluir páginas, cancelar e salvar edição, alternar HOME e gaveta, reiniciar e validar que os vínculos permanecem. Verificar legibilidade e espaço de grade em aparelhos pequenos. Posicionamento em células requer política de ocupação conjunta com atalhos e relógio em etapa posterior.
