# Validação 1.0.440+440 — Revisão de estabilidade

Base local: ZIP 1.0.439, pubspec 1.0.439+439. GitHub main retornou 1.0.436+436, busca por UaiSentinela em duas contas Drive sem resultados. Não houve alteração remota. Revisados AGENTS, release/validação 439, manifesto, ciclo de vida da HOME, abertura externa, diagnóstico, cache e política de atualização; histórico e todos os módulos Flutter não foram reauditados integralmente.

## Testes executados
- 167 testes estáticos do launcher aprovados (seis novos contratos); não são testes de interface instrumentados.
- 28 testes complementares do atualizador e diagnóstico: 27 aprovados, um ignorado; a primeira tentativa usou nome incorreto de módulo, corrigido na repetição. A política de classificação de saída e correlação de PID foi exercitada pelo teste de diagnóstico.
- check_version_sync, check_release_consistency, check_latest_baseline, check_ci_contract e check_import_targets aprovados.
- verify_project.sh atingiu limite de 15 s (código 124), sem falhas reportadas até a interrupção. Não equivale a aprovação integral.
- Flutter analyze/test, build APK e testes instrumentados não executados: SDKs indisponíveis. Workflow preservado.

## Correções e limites
- Invalidação da geração do relatório visual em onPause e fechamento do diálogo, sem cancelar exportação explícita do TXT. A exportação iniciada após retorno do seletor continua dependente da Activity viva.
- Estado por identidade da instância de Activity, removido em onDestroy. O relatório continua restrito a classes próprias e não identifica apps externos. Horário dos eventos capturado antes do enfileiramento; podem existir perdas por fila cheia ou encerramento abrupto. O histórico continua limitado, não é um rastreador de terceiros. A corrida potencial entre persistência fatal e recuperação inicial ainda não foi tratada nesta revisão.
- Mantidas as afinidades e a API LauncherApps; não se adicionou controle de processos externos, permissões, serviço ou intervenção nos recentes do Android.
- A causa do problema no ChatGPT não está comprovada. Não foram medidos consumo de bateria, RAM ou fluidez em aparelho real. Roteiro comparativo e regressões em `docs/TESTE-MOTO-G60-440.md`.
- Encerrada a sequência de entregas planejadas, não a validação de estabilidade física.
