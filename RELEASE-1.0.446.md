# Uai Sentinela 1.0.446+446 — Diagnóstico compartilhado e recuperação por sessão

- Diagnóstico geral acessível pela HOME, com estado do launcher no relatório compartilhado.
- Registros de falhas e ações separados por sessão para proteger evidências durante a recuperação.
- Ciclo de vida registra raiz da tarefa, recriação e finalização sem identificar aplicativos externos.

O coletor `AppDiagnostics` existente permanece único. O menu Sistema e diagnóstico da HOME abre o diagnóstico geral; o resumo nativo filtrado e exportação TXT continuam disponíveis sem inicializar Flutter. O relatório geral inclui o último estado HOME observado e os eventos de ciclo de vida das Activities próprias. As chaves de falhas e ações usam ID de sessão; registros legados continuam legíveis. A recuperação escolhe a falha anterior mais recente compatível com o início salvo, preserva até três incidentes e limpa somente chaves antigas capturadas após persistência; múltiplas falhas antes de uma recuperação podem ser condensadas na mais recente. Ações de sessão antiga são limpas após gravar a sessão atual. Falha inesperada na recuperação bloqueia novas gravações da sessão anterior e confirmação de incidentes; reiniciar pode permitir nova tentativa. A primeira atualização de formato ainda depende do último clique legado. O relatório não observa o processo do ChatGPT nem prova sua saída. Sem novo serviço, permissão ou dependência.

Base: ZIP local 1.0.445+445; GitHub main 1.0.440; Drive não localizado.
