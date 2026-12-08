# Validação Uai Sentinela 1.0.484+484

Base exclusiva: ZIP local 1.0.483+483, confirmado em pubspec. AGENTS, README, CHANGELOG, ARCHITECTURE, release e validação anteriores consultados. Sem consulta ou upload remoto.

## Implementação
- Ações por toque prolongado na HOME e gaveta: segurar e soltar abre menu, segurar e deslocar acima do limiar de toque inicia o arraste existente; cancelamento e mudança de catálogo invalidam a interação. Dock e lista de pasta também têm menu de ações. Leitor de tela mantém acesso direto ao menu.
- Seletor de posições exatas reutiliza as 24 células existentes; linhas contadas de baixo, colunas da HOME (estimadas a partir da largura e insets quando aberto na gaveta), vagas ou troca com atalho existente; valida snapshot e página antes de gravar. Sem aumento de capacidade, alteração de formato ou migração. Células fora da área visível podem exigir rolagem.
- ACTION_DELETE com URI package, confirmação e restrições do Android; exclui o próprio pacote, apps de sistema e atualizações de apps de sistema. Única nova permissão normal REQUEST_DELETE_PACKAGES, presente nos dois manifests. Não usa DELETE_PACKAGES, não realiza remoção silenciosa, não grava remoção antes de confirmação. Catálogo segue a atualização existente; posições de atalhos indisponíveis são preservadas pela política anterior.
- Sem mudanças em AL Sistemas, protocolo, permissões de monitoramento, dependências e workflow. Uma asserção histórica de quantidade de menus atualizada de 7 para 8 e verifica nova rota.

## Testes efetivos
- 339 testes estáticos do launcher, incluindo 3 novos.
- 18.761 verificações Kotlin/JVM de células, preservação de membros, decisões de toque e elegibilidade de desinstalação. Não exercitam MotionEvent, instalador nem interface real.
- Versionamento, consistência, novidades e 9 testes de startup aprovados; verificador integral interrompido pelo limite de tempo do ambiente, sem falha registrada nas etapas concluídas. Integridade do pacote conferida separadamente.
- Flutter e Android SDK indisponíveis; analyze, testes Flutter, APK e homologação em aparelho pendentes.

## Homologação necessária
Instalar sobre 1.0.483; testar toque simples, segurar e soltar, segurar e arrastar da gaveta/HOME, cancelar, troca de atalhos e células vazias, modos de gaveta, dock, pasta, TalkBack, abrir desinstalação de app de teste e cancelar/confirmar, restrições de administrador, retorno do Android, relógio e backup. Não desinstalar apps essenciais para testar.
