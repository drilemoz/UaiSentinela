# Uai Sentinela 1.0.464

## 1.0.464+464 — Sincronização periódica em primeiro plano

- Central AL Sistemas: autorização explícita, escolha de 15/30/60/120/240/480/1440 minutos e categorias técnicas independentes (bateria básica, avançada, recursos e rede). Desativada por padrão; autorização local vinculada ao ID e origem do vínculo, armazenada em arquivo privado sem backup. Sem localização, inventário ou histórico automático.
- Agendamento pelo ciclo de vida da LauncherActivity, somente quando retomada; pausa remove callbacks, cancela novas tentativas e invalida a geração. Um envio HTTP já iniciado pode terminar. Primeiro envio após o intervalo, nova sessão de processo reinicia a contagem. Sem serviço em segundo plano, wake lock ou permissões novas; não funciona com tela apagada ou outro aplicativo aberto.
- Relatório inclui `syncPolicy` com consent=true e intervalMinutes. Sem internet validada ou operação concorrente, aguarda próximo intervalo. O reenvio automático aceita somente pendência periódica com mesmo intervalo e escopo; a recuperação manual compatível pode repetir o intervalo original após confirmação. Não há envio automático de pendências manuais. Novo relatório remove categorias omitidas no servidor, inclusive localização/inventário anteriormente compartilhados; envio manual novo sem política remove a indicação de intervalo até o próximo periódico. Desativar não transmite relatório nem apaga dados já enviados; revogação no painel permanece disponível.
- Base local 1.0.463+463 e contrato AL Sistemas 3.0.87. Sem consulta remota, mudanças na VPS, permissões, dependências ou workflows. Homologação em Android/VPS pendente.

[Notas](RELEASE-1.0.464.md) · [Validação](VALIDATION-1.0.464.md)

