# Validação 1.0.439+439 — Desempenho e consumo energético

Base: ZIP local 1.0.438 (pubspec 1.0.438+438); GitHub drilemoz/UaiSentinela main retornou 1.0.436+436; busca em duas contas Drive por UaiSentinela sem resultados. Nenhuma modificação remota. Regras AGENTS, release e validação 438 e componentes de launcher relevantes revisados; histórico antigo não reauditado integralmente.

## Executado
- 161 testes estáticos de launcher aprovados, incluindo cinco novos contratos; quatro testes antigos atualizados para a nova condição de visibilidade, temporização e acessibilidade, sem remover suas verificações de comportamento.
- 300 casos Kotlin/JVM da política de agendamento e prazo de consulta aprovados. Não compilam classes Android.
- 14 testes complementares do atualizador (367, 369 e 404) aprovados.
- check_release_consistency, check_version_sync, check_latest_baseline, check_ci_contract e check_import_targets aprovados.
- verify_project.sh interrompido por limite de 15 s, código 124; sem falhas reportadas até a interrupção, não equivale a aprovação integral.
- Flutter analyze/test, compilação Android e testes instrumentados não executados (SDKs indisponíveis). Workflow preservado.

## Decisões e limitações
- O temporizador próprio da HOME só permanece agendado enquanto há consumidores visíveis: relógio clássico, energia ou widget interno de dados. Sem consumidores, nenhum tick periódico próprio; o TextClock desktop mantém seu comportamento nativo. Não há promessa de zerar o consumo do processo, do widget externo, dos serviços, de diagnósticos ou da rede.
- O painel de energia mantém atualização manual e intervalo nominal máximo de 15 s enquanto ativo; outras transições/consumidores podem antecipar a leitura. O relógio clássico acompanha o minuto; consultas de memória/armazenamento e tempo ligado têm intervalos mínimos de 30 e 60 s respectivamente, respeitando o prazo independente; a entrega depende do Looper e da visibilidade. Não há alarmes ou wake locks adicionados. O cálculo de bateria continua síncrono quando solicitado; avaliar latência real antes de mover para worker.
- Agrupamento de mudanças de pacote em janela de 350 ms após o último evento, cancelando consultas antigas e mantendo appsDirty até novo resultado; em pausa remove o callback e retoma atualização ao voltar. Durante a janela, a lista pode exibir dados anteriores. O cache de ícones é invalidado no resultado válido conforme a lógica existente. Nenhuma mudança no gerenciamento de tarefas de terceiros.
- Testar Moto G60: HOME desktop com e sem relógio, gaveta, painel clássico, energia manual e automática, trocar widgets internos, bloquear/desbloquear, alternar HOME/ChatGPT/recentes, instalar/atualizar/desinstalar app e verificar catálogo/atalhos. Comparar consumo, PSS, tempo de renderização e frequência das consultas com 438 sob condições equivalentes. Não há medições reais de bateria ou fluidez, nem confirmação da causa/solução do desaparecimento do ChatGPT.
- Próxima etapa: 1.0.440, regressões e estabilidade geral.
