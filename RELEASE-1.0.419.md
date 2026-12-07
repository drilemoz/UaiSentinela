# Uai Sentinela 1.0.419+419

- Suporte a um widget externo do Android na área rolável da tela inicial.
- Seleção de provedores, autorização e configuração pelo sistema, com remoção e três alturas.
- Persistência local do vínculo, limpeza de IDs órfãos e escuta limitada ao ciclo visível do launcher.

Engrenagem → Widgets externos. Limite de um widget do perfil atual. A interface usa AppWidgetHost e AppWidgetManager, com solicitação ACTION_APPWIDGET_BIND se necessário e configuração do provedor quando declarada. A permissão BIND_APPWIDGET é declarada, mas não concede acesso privilegiado: o sistema controla a autorização. O estado é persistido via AtomicFile na pasta noBackupFilesDir, com validação de propriedade e componente; cancelamento libera o ID. O host tem ID dedicado e escuta entre onStart/onStop. A área fica dentro do painel superior rolável, oculta na gaveta. Alturas de 120, 180 ou 300 dp; widgets que exigem dimensões maiores podem não se adaptar. Não há suporte a arrastar/redimensionar livremente, múltiplos widgets, perfil de trabalho, fixação por outros apps ou restauração de IDs entre dispositivos. Nenhuma dependência nova.
