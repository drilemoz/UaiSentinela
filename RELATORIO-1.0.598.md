# Relatório técnico — Uai Sentinela 1.0.598+598

## Evidência do Moto G60

Diagnóstico local 597, Android 12 (API 31), recebido em 09/12/2026. HOME e DRAWER apresentam `DOWN_APP` seguido de `PRESS_TARGET_LOST` e `TAP_REJECTED_TARGET`; também há toque curto de 46 ms com rejeição e um longo bem-sucedido com `FALLBACK_HOLD`, `MENU_PREVIEW`, `PRESS_MENU`. HOME tem ainda `DOWN_OTHER` e `GRID_LONG_EMPTY`; não há evidência suficiente para afirmar que esses toques atingiram uma célula ocupada. `lowMemory: false`, aproximadamente 1,38 GB de RAM disponível e zero incidentes não reconhecidos. O relatório não indica crash como causa do defeito. O motivo exato da perda do alvo ainda não é comprovado fisicamente.

## Base e escopo

ZIP 597, SHA-256 `8e5abdbc516206de121e4fff023e67c585f20f1d561d47aec6fb9f6ad1b8cbeb`; ZIPs locais conferidos pelo pubspec. GitHub main confirmado 597. Pasta Drive consultada sem arquivos retornados; nenhum upload/exclusão/publicação remota. Fila visual de 10/10 etapas mantida, sem mudança visual, de permissões, assinatura, dependências ou serviços. Sem limpeza de dados.

## Correção

A 597 exige repetir `iconAt()` no timer e na soltura, inclusive depois de `DOWN_APP`, e valida o índice de filho a partir de `firstVisiblePosition`. Essas verificações podem rejeitar a seleção original mesmo quando o vínculo capturado continua válido. A 598 registra componente e posição do adapter em `PendingAppPress` e revalida a célula por sua associação real, sem usar o segundo hit-test como condição de aceitação. Quando o filho é recriado, procura unicamente o mesmo componente na mesma posição, comparado com os dados atuais. Rejeita vínculo ausente, pasta, posição trocada, outro componente, célula ocultada ou recuperação ambígua. O dock preserva sua verificação por componente. Os controles de movimento, arraste, gestos, multitoque, cancelamento, página, área, ciclo de vida, callbacks nativos e acessibilidade permanecem; o UP acima do slop não tenta recuperar um alvo.

Novos eventos: `PRESS_ANCHOR_REUSED` (o vínculo permaneceu válido embora o hit antigo discorde), `PRESS_ANCHOR_REBOUND` (célula recriada), `PRESS_CONTEXT_INVALID`, `PRESS_SLOT_INVALID`, `PRESS_DOCK_INVALID`, `PRESS_BINDING_INVALID`. Eventos sem nome de app, pacote ou coordenadas. Os eventos anteriores continuam disponíveis.

Arquivos principais (cada um espelhado): `LauncherActivity.kt` 2826 → 2843 linhas, 156950 → 158114 bytes; `LauncherGridHit.kt`, `LauncherPhysicalPressRouter.kt`, `LauncherInteractionTrace.kt`. Novos contratos e testes JVM em `tool/test_launcher_press_anchor_598.py` e `tool/kotlin_tests/grid_hit_591/`. Metadados, histórico Sobre e novidades sincronizados. Corrigida também a entrada histórica do CHANGELOG 597 que havia sobrescrito o cabeçalho 596; notas anteriores preservadas.

## Testes
- 637 contratos estáticos do launcher aprovados (incluindo cinco novos). Três arquivos de contratos históricos atualizados para verificar a identidade/posição no resolvedor novo, sem retirar proteção de gestos ou de navegação.
- 674 verificações Kotlin/JVM aprovadas em dublês de APIs Android: grade e roteador físico reais, 32 células, extremidades, perda do hit nativo, índice transitório, substituição/rejeição de vínculo, toque curto de 46 ms, pressão de 402 ms, movimento, multitoque e cancelamento. 25 verificações adicionais de gesto e abertura aprovadas. Não são testes instrumentados.
- Versão, build, baseline, release, catálogo, contrato CI e imports locais passaram.
- `tool/verify_project.sh` iniciado; log parcial registra 975 testes em 70 grupos (974 aprovados, 1 pulado), sem falhas registradas até a interrupção do processo. Não foi obtido código final de saída. Não declarar verificador integral aprovado.
- Flutter, Dart e Android SDK não encontrados no ambiente. Analyze, testes Flutter, compilação do APK e teste físico no Moto G60 não executados.
- Fonte espelhada entre `tool/android/launcher_home` e Android ativo. ZIP validado sem remoção de arquivos da base.
- O diagnóstico 597 comprova rejeição do alvo; a causa física do desacordo de coordenadas ou vínculo ainda precisa ser confirmada. A recuperação 598 deve ser testada nas posições que falhavam. Não há confirmação de correção definitiva.

## Teste físico recomendado

Sem reinstalação limpa: instalar APK 598 por atualização normal. Nas mesmas posições que falhavam (Drive no canto superior esquerdo e ícones das extremidades após rolagem), tentar toque rápido, manter dedo imóvel até aparecer o menu, soltar e arrastar deliberadamente. Repetir na HOME, no dock e nas pastas. Conferir rolagem, TalkBack e multitoque. Se persistir, exportar o diagnóstico imediatamente após as tentativas e registrar posição e tipo de gesto; os novos eventos ajudarão a distinguir contexto e vínculo. Não declarar defeito resolvido até observar o comportamento real.
