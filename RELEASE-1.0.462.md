# Uai Sentinela 1.0.462

## 1.0.462+462 — Central AL Sistemas: aparência e conexão simplificada

- Janela nativa com tema claro/escuro, tokens LauncherDesign, superfície opaca, cartões, campos e botões estilizados; opções técnicas recolhidas e ajuda separada.
- Origem padrão `https://painel.iguatama.online` pré-preenchida, editável em configurações avançadas. Nenhuma conexão antes de autorização inicial. Atalho abre o painel no navegador sem transmitir o convite. Convite individual continua obrigatório; não existe cadastro anônimo nem credencial administrativa embutida.
- Após confirmação, cria ID local se ausente, grava endereço, efetua pareamento, consulta capacidades e envia primeiro relatório sem categorias de telemetria. Falha posterior ao pareamento preserva credencial e informa que a verificação ou relatório não foi confirmado; reenvio manual sem categorias pode recuperar pendência.
- Ao abrir a central já vinculada, verifica automaticamente a conexão autenticada; não envia relatório automaticamente nessa reabertura. A seleção manual de bateria, recursos, rede e localização aproximada permanece desmarcada e exige confirmação por envio. Sem coleta periódica, execução remota ou localização em segundo plano.
- Base local 1.0.461+461; Drive/GitHub não consultados. Sem alterações na VPS, permissões, dependências ou workflow. Inventário e sincronização periódica continuam pendentes.

[Notas](RELEASE-1.0.462.md) · [Validação](VALIDATION-1.0.462.md)

