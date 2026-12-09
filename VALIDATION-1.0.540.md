# Validação 1.0.540+540 — 09/12/2026

- Base 1.0.538+538 confirmada no ZIP e no pubspec.yaml da main do GitHub. Pasta Uai Sentinela no Drive consultada, sem ZIP. Sem alterações remotas.
- Entrega cumulativa 539–540; sem pacote intermediário.
- 529 testes estáticos do launcher aprovados; contratos anteriores de menu atualizados para a nova estrutura; três novos contratos de apresentação, gaveta e espelhamento.
- 12 verificações Kotlin/JVM de posicionamento acima/abaixo, margens e espaço limitado aprovadas. Não equivalem a teste de PopupWindow no Android.
- check_release_consistency.py, check_version_sync.py e check_latest_baseline.py aprovados.
- verify_project.sh executado por 15 s, interrompido pelo limite local (124), sem falha relatada até a interrupção. A pequena unificação final do editor foi novamente submetida aos 529 testes estáticos e aos três verificadores de versão/base.
- Flutter e Android SDK indisponíveis: analyze, flutter test, compilação APK e interação real pendentes.
- LauncherActivity.kt: 3563 → 3524 linhas. Renderer e política de posicionamento isolados; editor reutiliza o formulário de nome. Total 78 fontes Kotlin do launcher, espelhadas. Sem mudanças em outros módulos além dos metadados de versão.
- Menu com ações Desinstalar (quando permitido), Informações, Ocultar/Mostrar e Editar; Remover atalho na HOME/dock quando aplicável. Ações de organização anteriores permanecem acessíveis pelo editor, até os gestos correspondentes serem validados. Sem âncora válida, menu central; em falha de popup, diálogo apenas depois da soltura. O seletor de ícones existente aplica a escolha independentemente de salvar o nome.
- Gaveta: controle físico em todos os modos (exceto exploração por toque e fling, preservados). Pesquisa adia rebind durante gesto/menu/arraste. Ações sem mutação não forçam atualização completa da grade. Organização explícita e movimentação continuam em validação; não alegamos correção integral dos gestos.
- Testar toque curto e longo nos modos de gaveta, menus nas bordas/tema escuro, rolagem e arraste, pesquisa durante interação, editar/ocultar/remover atalho, voltar HOME e confirmar diagnóstico.
