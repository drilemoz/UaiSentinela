# Validação Uai Sentinela 1.0.493+493

Base exclusiva: ZIP local 1.0.492+492, conferido no pubspec.yaml e CRC. AGENTS, README, ARCHITECTURE, CHANGELOG, release e validação anteriores consultados. Sem consulta ao Drive/repositório remoto, por escopo da rodada.

## Implementação
- Preferência existente `drawerTransition` ampliada para `none`, `fade`, `slide`, `zoom`. Padrão `none` e valores anteriores preservados; validação de backup usa o mesmo conjunto de valores, sem novo esquema.
- Efeito de entrada na grade recém-renderizada: fade 150 ms; slide de 16 dp ao abrir e -12 dp ao retornar, 180 ms; zoom discreto de 96% ou 98%, 180 ms. Não há animação de saída da tela anterior nem atraso na troca de modo. A paginação horizontal mantém o fade anterior somente quando selecionado.
- `ValueAnimator.areAnimatorsEnabled()` respeita animações desativadas pelo Android (minSdk 29). Cancelamento e restauração de alpha, escala e translação ao tocar, trocar modo, pausar ou destruir. Sem animação quando inativo, não anexado, em organização/arraste ou retornando à HOME com widgets externos visíveis; evita desalinhamento da camada de widgets. Não há capturas de tela, temporizadores próprios ou alteração da geometria salva.
- SDK 36, permissões, integração AL Sistemas, dependências e workflow preservados.

## Testes executados
- 366 testes estáticos de launcher aprovados (3 novos). O primeiro ensaio teve 2 falhas de contratos de ordem textual por inserir reset antes de renderWallpaper; preservada a sequência anterior e repetida a suíte com sucesso. Um contrato estático e um teste Kotlin históricos de animação foram atualizados para o comportamento ampliado.
- 150 verificações Kotlin/JVM de política de movimento e backup e 423 de regressão da aparência passaram (compilação e execução isoladas).
- 9 testes de inicialização, verificadores de release, versão, baseline e catálogo aprovados.
- Verificador integral interrompido por timeout de 20 segundos, código 124, 10 grupos unittest aprovados, nenhuma falha registrada antes da interrupção.
- Flutter, Dart e Android SDK indisponíveis. Não executados Flutter analyze/test, compilação APK, teste visual de gestos e medição de FPS/RAM/bateria. Homologar alternância rápida, arraste da gaveta para HOME, animações desativadas e retorno com widgets. O efeito é apenas da grade de destino, sem animação de janela ou transição completa de páginas HOME.
