# Validação 1.0.446+446

Base: ZIP local 1.0.445+445 (1826 arquivos). GitHub main retornou 1.0.440; buscas nas duas conexões Drive sem resultados. Nenhuma publicação, exclusão ou upload remoto.

## Executado

- 193 testes estáticos do launcher: OK.
- 24 testes complementares (recuperação, privacidade de UI e atualizador): OK.
- 48 verificações Kotlin/JVM de chaves de sessão e limpeza após escrita concorrente simulada: OK. Não exercitam SharedPreferences real nem o crash handler Android.
- check_version_sync, check_release_consistency, check_latest_baseline, check_ci_contract, check_import_targets: OK.
- tool/verify_project.sh: interrompido por timeout de 15 s (124), sem falhas no trecho executado.
- Flutter e Android SDK indisponíveis; analyze, flutter test, build e validação física não executados.

## Validação física pendente

1. Abrir Configurações do launcher > Sistema e diagnóstico > Diagnóstico geral. Verificar seção HOME e eventos de ciclo de vida.
2. Exportar resumo do launcher pela opção existente; verificar que não inclui nomes de apps externos, credenciais ou dados de monitoramento.
3. Alternar HOME e Sentinela, girar quando permitido e mudar tema; conferir estados raiz/recriação/finalização.
4. Comparar comportamento dos recentes do ChatGPT com a HOME original e a HOME Sentinela. O relatório só observa o próprio processo; ausência de erro não prova ausência de falha externa.
5. Em ambiente de teste Android, simular crash em duas inicializações e escrita de UI durante recuperação; confirmar que a chave atual sobrevive. Simular falha de gravação; confirmar preservação de evidência e bloqueio de confirmação. Não provocar falhas na instalação de uso cotidiano.
6. Verificar leitura do formato legado e exportação do incidente. Retenção continua limitada a três incidentes, com seleção da falha anterior mais recente por recuperação; ações legadas ainda dependem do último registro antigo.
