# Teste manual no Moto G60 — Android 12

Objetivo: separar a falha de aplicativos recentes do comportamento normal de recriação do aplicativo. Não é necessário root, ADB ou computador. Não apague dados nem desinstale aplicativos; salve rascunhos importantes antes de começar. A atualização deve ter a mesma assinatura do APK instalado.

## A. Comparação de launchers
1. Em Ajustes do Android → Apps → Apps padrão → App de início, selecione o launcher original da Motorola.
2. Abra ChatGPT pelo ícone; observe a tela, sem expor mensagens pessoais. Pressione Home (não Voltar) e abra Recentes. Registre se o cartão está presente e se a tela é retomada ao tocá-lo.
3. Repita três vezes. Faça a mesma sequência com outro aplicativo, por exemplo o navegador.
4. Selecione o Uai Sentinela 1.0.440 como início padrão e repita os passos 2–3, abrindo pela gaveta. Se possível, repita com atalho no dock.
5. Repita com a navegação por três botões e por gestos (Ajustes → Sistema → Gestos → Navegação no sistema; nomes podem variar). Anote a configuração original e restaure-a após o teste.
6. Anote horário, modo de navegação, presença do cartão, tela retomada ou reiniciada, ocorrência com outro app. Não deslize o cartão para removê-lo durante a comparação. Se o problema impedir uso normal, volte ao launcher original.
7. No Sentinela, abra configurações do launcher → Diagnóstico do launcher padrão → Exportar TXT, se disponível, logo após a ocorrência. O TXT contém dados do próprio processo; revise antes de compartilhar. Ele não consegue confirmar o encerramento de outro aplicativo.

| Launcher | Navegação | Aplicativo | Tentativa | Cartão aparece? | Retoma ou reinicia? | Horário |
|---|---|---|---|---|---|---|
| Motorola | Gestos | ChatGPT | 1 | | | |
| Sentinela | Gestos | ChatGPT | 1 | | | |
| Motorola | 3 botões | ChatGPT | 1 | | | |
| Sentinela | 3 botões | ChatGPT | 1 | | | |

A ausência do cartão não comprova morte do processo. Uma tela recriada não comprova remoção da tarefa. Se ocorrer apenas com gestos e Sentinela, investigar integração do sistema de recentes; se ocorrer em ambos os launchers, investigar também o app, configuração de bateria e pressão de memória. Não tratar essas hipóteses como confirmação.

## B. Regressões da HOME
- Atualizar sem limpar dados: verificar favoritos, dock transparente, gaveta central, nomes, relógio e widget externo.
- Arrastar para célula vazia e ocupada; voltar à HOME e reiniciar. Verificar que as posições persistem.
- Mover, ajustar, remover e recolocar relógio; testar rotação se habilitada. A grade pode ficar menor quando relógio ocupa o meio.
- Abrir/fechar seletor de widgets; validar prévias e fluxo de configuração; cancelar uma inclusão.
- Abrir diagnóstico e imediatamente minimizar; nenhum diálogo atrasado deve aparecer. Reabrir, exportar TXT, retornar e conferir gravação.
- Abrir apps repetidamente, alternar com recentes, bloquear e desbloquear. Verificar ícones após retorno.
- Instalar/atualizar/remover um aplicativo de teste; confirmar atualização do catálogo. Verificar monitoramento e atualização manual em Sobre.
- Não concluir estabilidade de bateria ou memória apenas pela ausência de falha em poucas tentativas.
