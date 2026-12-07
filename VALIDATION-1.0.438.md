# Validação 1.0.438+438 — Memória do launcher

Base: ZIP local 1.0.437, pubspec 1.0.437+437; GitHub drilemoz/UaiSentinela main 1.0.436+436 (mais antigo). Busca nas duas contas Drive por UaiSentinela não retornou resultados. Nenhuma modificação remota. Regras AGENTS e notas de continuidade recentes verificadas; histórico antigo não reauditorado integralmente.

## Executado
- 156 testes estáticos do launcher, 5 novos, aprovados.
- 280 casos Kotlin/JVM de política de memória (classes de heap, low RAM e níveis de pressão), aprovados. Não compilam a interface Android.
- 14 testes complementares do atualizador (367, 369, 404), aprovados.
- check_release_consistency, check_version_sync, check_latest_baseline, check_ci_contract, check_import_targets: aprovados.
- verify_project.sh: interrompido por limite de 15 s (exit 124); sem falhas reportadas até a interrupção, não equivale a aprovação integral.
- Flutter analyze/test, compilação Android, testes instrumentados e medição de PSS/RSS: não executados (SDKs indisponíveis). Workflow preservado.

## Decisões e limitações
- Orçamentos são limites do cache, não da RAM total: 1/2/4 MiB para ícones; pressão reduz a 1 MiB/512 KiB/256 KiB, mantendo teto menor até retomar após onStop. Cache de previews inicialmente 2 MiB e sujeito à mesma política de pressão. Imagens visíveis, recursos temporários, Flutter e serviços não são abrangidos. Não há promessa de economia real medida.
- Em onStop são canceladas cargas enfileiradas de ícones, invalidada a geração e removidas postagens pendentes. Carga já em execução pode completar rasterização, mas não publicar/cachear resultado obsoleto. Não reciclar bitmaps visíveis. Em onResume após stop, restaura orçamento e atualiza grade/dock uma vez. A retomada poderá demandar novas rasterizações e placeholders temporários; não há alteração de posição persistida. O executor de catálogo continua com um worker e remove tarefas canceladas da fila. Sem nova thread permanente, serviço ou permissão.
- O seletor de widgets continua fechando no onStop; pressão na HOME visível reduz seu cache sem descartar widgets vinculados nem prévias visíveis. O widget externo ativo continua com seu fluxo de host existente.
- Testar Moto G60: alternar HOME/ChatGPT/recentes em gestos e três botões, navegar rapidamente pela gaveta, abrir/fechar seletor, verificar atalhos/scroll/relógio/widget após retomar, comparar PSS e RSS com 1.0.437 nas mesmas condições, observar trimMemory e iconCacheSuspended no diagnóstico. Confirmar ausência de encerramentos, medir custo de rasterização em retomada. O desaparecimento do ChatGPT não tem causa confirmada; nenhum app externo é encerrado pela alteração.
- Próxima etapa: 1.0.439, desempenho e consumo energético.
