# Uai Sentinela 1.0.591 — correção prioritária de toque prolongado

Base confirmada: ZIP local 1.0.590+590 e GitHub main 1.0.590+590. Pesquisa em duas contas Google Drive sem resultado. Diagnóstico e vídeo são da versão instalada 1.0.584 (Android 12/API 31).

## Evidência
Eventos 331–335 e 339–353 mostram DOWN_APP / FALLBACK_HOLD / MENU_PREVIEW / PRESS_MENU. Eventos 336–338, 354–359, 367–372 e 388–390 mostram DOWN_OTHER / GRID_LONG_CLICK / UP, sem confirmação do menu. Eventos 360–364 mostram cancelamento. Vídeo mostra células destacadas sem menu e menus funcionando em outras posições. A causa exata do hit-test divergente no aparelho não está provada pelo log: ele não inclui posições, componentes nem coordenadas. O código anterior dependia de `getLocalVisibleRect` de cada filho e da validação do índice visível; o Android reconhecia cliques longos em células não identificadas pelo detector próprio. Sem evidência de crash ou pressão de memória.

## Mudanças
- `LauncherGridHit`: primeiro usa `GridView.pointToPosition` em coordenadas relativas à grade, com conversão de tela e limite visível; fallback estrito anterior somente quando o Android não informa posição. Valida posição, filho atual e identidade do componente. Não escolhe outro app quando o alvo nativo é vazio, pasta ou obsoleto.
- `LauncherAppsAdapter`: registra posição de vínculo em toda reciclagem; valida vínculo de pasta.
- `LauncherActivity`: callbacks nativos usam posição recebida; diagnóstico discrimina app, pasta, vazio, vínculo inválido, alvo perdido e menu direto. Limpa destaque na rejeição e não oferece menu de área vazia em vínculo obsoleto. Preserva proteção contra movimento, toques múltiplos, widgets, relógio, dock, navegação, pastas e drag.
- Espelhos Kotlin sincronizados. Contrato 547 foi atualizado: a posição nativa é usada apenas junto da identidade da célula, não como substituto da validação. Novos quatro contratos e teste Kotlin/JVM com dublês.
- Metadados, histórico, catálogo de novidades e notas sincronizados. Corrigido título histórico 588 que estava incorretamente duplicado como 590 no CHANGELOG; nenhum conteúdo histórico removido.

## Progresso
Correção extraordinária 591. Padronização segue em 60% (6/10); próximas duas etapas, APIs/armazenamento/backup e diagnósticos/histórico/estatísticas, ficam para 593; conclusão visual prevista na sequência 595. Nenhuma das etapas visuais pendentes foi executada nesta correção.

## Testes e limitações
Ver VALIDATION-1.0.591.md. Não há garantia de correção física até repetir o teste no Moto G60. A execução JVM simula clipping, sem reproduzir o Android real. Não houve upload ou exclusão de versões no Drive, nem commit remoto. SDK 36, assinatura, applicationId e workflow preservados.
