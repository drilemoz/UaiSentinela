# Uai Sentinela 1.0.417+417

- Painel nativo AL Sistemas com diagnóstico local da rede e estado explícito da sincronização.
- Identidade aleatória da instalação, criada somente por ação do usuário e armazenada sem backup.
- Descritor local versionado e atalho configurável; nenhum envio de dados ou endpoint presumido.

Acesso em Engrenagem → AL Sistemas ou pela faixa Widgets e atalhos. A rede é avaliada pelo Android apenas ao abrir ou atualizar o painel; internet validada não significa servidor acessível. Criar ID gera um UUID v4 privado, persistente na instalação, sem identificador de hardware e sem backup. O descritor local contém esquema, ID, pacote e versão instalada. A integração online permanece desativada até validar o contrato real do AL Sistemas; não há autenticação, envio, fila de sincronização nem rastreamento implementados. Nenhuma permissão ou dependência adicional.
