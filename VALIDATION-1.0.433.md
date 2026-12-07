# Validação 1.0.433+433 — Ciclo de vida e abertura de aplicativos

Base: ZIP local 1.0.432, pubspec 1.0.432+432. Não verificada versão remota nesta entrega; não publicado no GitHub nem no Drive. Nenhuma alteração de manifesto, permissões, SDK (compile/target 36, min 29), dependências ou workflow. Espelhos do bootstrap idênticos.

## Alterações e limites
- Abertura de apps externos de todas as áreas passa pelo serviço LauncherApps.startMainActivity para o perfil atual. Fallback por Intent.makeMainActivity somente se serviço nulo. Exceções do serviço não provocam nova tentativa por outro caminho. API oficial: https://developer.android.com/reference/android/content/pm/LauncherApps . A política de tarefas do Android pode ser equivalente à do Intent anterior. Nenhuma confirmação de correção do ChatGPT.
- Bloqueio de duplo toque por 600 ms enquanto HOME ativa; reiniciado em onResume ou falha. Retorno por intent HOME/LAUNCHER fecha gaveta ou organização apenas se necessário, sem reconstrução redundante da grade já aberta. Sem mudanças de posição de ícones ou widgets.
- Diagnóstico registra despacho externo (não sucesso do alvo), raiz da tarefa HOME, foco, recriação por aparência e trim de memória; não grava nomes/pacotes de apps externos. A versão não consegue acessar causas de morte de processos de outros apps sem privilégios do sistema.

## Testes executados
- 129 testes estáticos de launcher: OK (5 novos; 1 contrato anterior ajustado ao fluxo unificado).
- 25 testes direcionados de atualização, versão e startup: OK.
- check_version_sync, check_release_consistency, check_latest_baseline: OK.
- verify_project.sh: executado com limite de 18 s; timeout 124, testes concluídos até então sem falhas reportadas. Verificação integral não concluída.
- Flutter analyze/test, build Android e testes em aparelho: não executados; Flutter/SDK Android não disponíveis.

## Regressão manual pendente
1. Definir Sentinela como HOME, abrir ChatGPT pelo dock/desktop/gaveta conforme disponível, manter conversa aberta e pressionar Início; abrir recentes, confirmar cartão e voltar à mesma conversa. Repetir 10 vezes e comparar com launcher original.
2. Repetir com Chrome e outro app, com navegação por gestos e três botões (se disponível). Anotar se falha ocorre ao pressionar Início, abrir recentes ou voltar ao app.
3. Testar bloqueio/desbloqueio, reinício do aparelho, instalação/remoção de app, widgets, pastas, dock, restauração e módulos.
4. Exportar TXT da central após reproduzir. Se persistir e houver acesso ADB, coletar logcat e dumpsys activity recents/activities e revisar informações pessoais antes de compartilhar. Relatório do Sentinela sozinho não comprova saída do ChatGPT.

Próxima etapa: dock transparente com gaveta central, 1.0.434. Arraste livre, relógio e seletor visual de widgets permanecem planejados.
