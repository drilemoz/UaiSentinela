# Validação 1.0.436+436 — Relógio da área de trabalho

Base confirmada: ZIP 1.0.435, pubspec 1.0.435+435; GitHub drilemoz/UaiSentinela main também em 1.0.435+435. Busca por UaiSentinela nas duas contas Drive sem resultados. Nenhuma alteração, publicação ou exclusão remota.

## Executado
- 146 contratos estáticos do launcher (6 novos); todos aprovados. Contrato histórico 429 atualizado para a superfície independente e remoção do relógio, mantendo verificações de visibilidade, espelhos e histórico.
- 497 verificações Kotlin/JVM de limites, geometria, ausência de sobreposição, restauração e chaves de backup (LauncherClock436Test.kt); todas aprovadas. Reexecutadas as 20 verificações Kotlin do backup 431: aprovadas.
- check_release_consistency, check_version_sync, check_latest_baseline e check_ci_contract: aprovados.
- verify_project.sh: timeout de 25 segundos (exit 124); nenhum erro informado antes da interrupção. Não equivale a aprovação integral.
- Flutter analyze/test, compilação Android e testes instrumentados indisponíveis neste ambiente (sem Flutter e Android SDK). Validar pelo workflow e dispositivo.

## Decisões e limitações
- Relógio único na primeira página; posição em proporções do espaço disponível, sem coordenadas fixas. Tamanho preferido 64 sp, intervalo 32–88 sp, autoajuste conforme espaço e escala de fonte.
- A grade de 24 células ocupa o maior retângulo vertical acima/abaixo do relógio, sem sobreposição. Pode haver área vazia e necessidade de rolar a grade quando o relógio estiver no meio; não implementa uma grade que contorne o relógio. Dock, widgets externos e outros controles permanecem fora da superfície de arraste. Posições lógicas salvas permanecem intactas.
- Tocar abre as ações; manter pressionado arrasta localmente. TalkBack e ajuste por sliders não dependem de arraste. A ação de remover preserva a configuração para readição. Preferências anteriores de visibilidade mantidas. O backup schema 1 aceita chaves novas e antigas; versões anteriores podem rejeitar backup que contenha chaves novas.
- Testar Moto G60: relógio padrão, toque, arraste para centro, bordas, cancelamento, ajuste 32/64/88 sp, remoção e readição, persistência após rotação/reinício, fonte ampliada, gaveta, pastas, dock e widgets externos, arraste de ícones, modo Organizar, TalkBack, gestos e navegação. Conferir que o relógio e atalhos não sobrepõem de fato e que o usuário consegue rolar a grade. Testar novamente ChatGPT minimizado e recentes; causa ainda não confirmada.
- Próxima etapa 1.0.437: seletor visual de widgets externos.
